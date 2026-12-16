/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { vi } from "vitest";
import { expectSaga } from "redux-saga-test-plan";
import { call } from "typed-redux-saga";
import { pipe } from "fp-ts/lib/function.js";

import {
	type A12ApplicationConfig,
	type Activity,
	type ActivityMap,
	addDataHandlers,
	type DataHandler,
	type DataProvider,
	isDataProvider
} from "@com.mgmtp.a12.client/client-core";
import { DocumentServiceFactory } from "@com.mgmtp.a12.kernel/kernel-md-facade";
import type { SupportedRequest } from "@com.mgmtp.a12.dataservices/dataservices-access";
import {
	type BuildRequestsParams,
	type DataOperation,
	DefaultRequestSelectorMap,
	maybeAsyncFnWrapper,
	type OverviewEngineDataLoader,
	OverviewEngineFactories,
	type OverviewModel,
	withOverviewEngine
} from "@com.mgmtp.a12.overviewengine/overviewengine-core";

import { withWorkflows, withWorkflowsDataHandlers } from "../../factories/internal/applicationFactory.js";
import { WorkflowsFactories } from "../../factories/index.js";
import { WorkflowsConstants } from "../../utils/index.js";

import { deserializeDocumentModel, readFile } from "../testUtils/testUtils.js";

type Feature = (cfg: A12ApplicationConfig) => A12ApplicationConfig;
// The Overview Engine and Workflows features require other configured features on type level, which are irrelevant here.
const overviewEngine = withOverviewEngine as unknown as Feature;
const workflows = withWorkflows as unknown as Feature;

const documentModel = deserializeDocumentModel(readFile("../resources/models/documentModels/Person_DM.json"));
const overviewModel: OverviewModel = JSON.parse(readFile("../resources/models/overviewModels/Person_OM.json"));

const TASK_CONSTRAINT = { operator: "not", operand: { operator: "undefined_match", field: "/A12WF/Task/ID" } };

const TASK_LIST = "taskList";
const TASK_FORM = "taskForm";
const PERSON_OVERVIEW = "personOverview";

const activities: ActivityMap = {
	[TASK_LIST]: createActivity(TASK_LIST, { view: WorkflowsConstants.TASK_LIST_VIEW, model: "Person_DM" }),
	[TASK_FORM]: createActivity(TASK_FORM, {
		view: WorkflowsConstants.TASK_LIST_VIEW,
		model: "Person_DM",
		instance: "Person_DM/1",
		formKey: "someForm"
	}),
	[PERSON_OVERVIEW]: createActivity(PERSON_OVERVIEW, { model: "Person_OM" })
};

function createActivity(id: string, descriptor: Activity.Descriptor): Activity {
	return { id, descriptor, activationTimestamp: 0, dataHolders: [{ descriptor }] } as unknown as Activity;
}

/** An activity action as created for a scene, which directly contains a model of the given type. */
function createAction(activityId: string, modelType: "overview" | "form") {
	return {
		type: "Activity/LOAD_DATA",
		payload: {
			activityId,
			modelsInScene: [{ loadingState: "notLoaded", direct: true, model: { name: `Person_${modelType}`, modelType } }]
		}
	};
}

/** Selects the data provider for an activity the way the Client does: the first one that can handle the data holder. */
function findDataProvider(
	cfg: A12ApplicationConfig,
	activityId: string,
	operation: DataProvider.Operation = "load",
	modelType: "overview" | "form" = "overview"
): DataProvider | undefined {
	const activity = activities[activityId]!;
	return (cfg.config.dataHandlers ?? [])
		.filter((handler: DataHandler) => isDataProvider(handler))
		.find((dataProvider) =>
			dataProvider.canHandle({
				activityId,
				operation,
				dataHolder: activity.dataHolders[0]!,
				activities,
				action: createAction(activityId, modelType) as never
			})
		);
}

const listDocumentsQuery: DataOperation.Query = {
	id: "query",
	type: "LIST_DOCUMENTS",
	paging: { pageNumbers: [0], pageSize: 20 }
};

/** Loads the data of the activity with the matching data provider and returns the requests built by its data loader. */
async function loadWith(cfg: A12ApplicationConfig, activityId: string): Promise<SupportedRequest[]> {
	const dataProvider = findDataProvider(cfg, activityId);
	expect(dataProvider).toBeDefined();
	const config: DataProvider.LoadConfig = {
		activityId,
		operation: "load",
		dataHolders: activities[activityId]!.dataHolders,
		details: {} as DataProvider.LoadDataActionPayload
	};
	recordedRequests.length = 0;
	await expectSaga(function* () {
		yield* call([dataProvider!, dataProvider!.provideData], config);
	})
		.withState({ activities })
		.run();
	expect(recordedRequests).toHaveLength(1);
	return recordedRequests[0]!;
}

function marker(name: string): OverviewEngineDataLoader["buildRequests"] {
	return (params: BuildRequestsParams) =>
		params.queries.map((query) => ({ id: query.id, method: name, params: query }) as unknown as SupportedRequest);
}

const recordedRequests: SupportedRequest[][] = [];
const originalCreateDataProviders = OverviewEngineFactories.createDataProviders;

describe("withWorkflowsDataHandlers", () => {
	beforeEach(() => {
		vi.spyOn(OverviewEngineFactories.dataLoader, "buildRequests").mockImplementation(marker("DEFAULT"));
		// Keep the Overview Engine's real canHandle, but replace the data loading by recording the requests the data
		// provider's data loader builds. This shows which data loader a data provider uses.
		vi.spyOn(OverviewEngineFactories, "createDataProviders").mockImplementation(
			(dataLoader = OverviewEngineFactories.dataLoader, moduleConfig) =>
				originalCreateDataProviders(dataLoader, moduleConfig).map((dataProvider) => ({
					name: dataProvider.name,
					canHandle: (config: DataProvider.CanHandleConfig) => dataProvider.canHandle(config),
					*provideData(config: DataProvider.ProvideDataConfig) {
						const params: BuildRequestsParams = {
							activityId: config.activityId,
							queries: [listDocumentsQuery],
							documentService: new DocumentServiceFactory().getDocumentService(),
							documentModel,
							overviewModel,
							requestSelectorMap: DefaultRequestSelectorMap
						};
						recordedRequests.push(yield* call(maybeAsyncFnWrapper(dataLoader.buildRequests.bind(dataLoader)), params));
					}
				}))
		);
	});

	afterEach(() => {
		vi.restoreAllMocks();
	});

	const customDataLoader: OverviewEngineDataLoader = {
		buildRequests: marker("CUSTOM"),
		handleResponses: () => ({ queryResults: [] }) as unknown as DataOperation.ResultSet
	};

	describe.each([
		["before", (cfg: A12ApplicationConfig) => pipe(cfg, workflows, overviewEngine)],
		["after", (cfg: A12ApplicationConfig) => pipe(cfg, overviewEngine, workflows)]
	])("withWorkflows %s withOverviewEngine", (_, setup) => {
		it("loads task lists with the Workflows data loader based on the default data loader", async () => {
			const cfg = setup({ config: {} });

			const [request] = await loadWith(cfg, TASK_LIST);

			expect(request).toMatchObject({ method: "DEFAULT", params: { constraint: TASK_CONSTRAINT } });
		});

		it("loads other overviews with the default data loader", async () => {
			const cfg = setup({ config: {} });

			const [request] = await loadWith(cfg, PERSON_OVERVIEW);

			expect(request).toStrictEqual({ id: "query", method: "DEFAULT", params: listDocumentsQuery });
			expect(findDataProvider(cfg, PERSON_OVERVIEW)!.name).toBe("OverviewEngineDataProvider");
		});

		it("wraps a custom overview data loader for task lists", async () => {
			const cfg = setup({ config: {}, overviewEngine: { dataLoader: customDataLoader } });

			const [request] = await loadWith(cfg, TASK_LIST);

			expect(request).toMatchObject({ method: "CUSTOM", params: { constraint: TASK_CONSTRAINT } });
		});

		it("uses a custom overview data loader for other overviews", async () => {
			const cfg = setup({ config: {}, overviewEngine: { dataLoader: customDataLoader } });

			const [request] = await loadWith(cfg, PERSON_OVERVIEW);

			expect(request).toStrictEqual({ id: "query", method: "CUSTOM", params: listDocumentsQuery });
		});
	});

	it("passes the Overview Engine module configuration to the task list data providers", () => {
		const moduleConfig = { infiniteScroll: { pageSize: 7 } };

		workflows({ config: {}, overviewEngine: { moduleConfig } } as A12ApplicationConfig);

		expect(OverviewEngineFactories.createDataProviders).toHaveBeenCalledExactlyOnceWith(
			expect.anything(),
			moduleConfig
		);
	});

	describe("with the formerly required explicit registration of the Workflows data providers", () => {
		const setup = (cfg: A12ApplicationConfig) =>
			pipe(
				cfg,
				addDataHandlers(...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader())),
				overviewEngine,
				workflows
			);

		it("loads task lists with the Workflows data providers registered by withWorkflows", async () => {
			const cfg = setup({ config: {}, overviewEngine: { dataLoader: customDataLoader } });

			const [request] = await loadWith(cfg, TASK_LIST);

			expect(findDataProvider(cfg, TASK_LIST)!.name).toBe("WorkflowsOverviewEngineDataProvider");
			expect(request).toMatchObject({ method: "CUSTOM", params: { constraint: TASK_CONSTRAINT } });
		});

		it("loads other overviews with the explicitly registered data providers, as before", async () => {
			const cfg = setup({ config: {} });

			const [request] = await loadWith(cfg, PERSON_OVERVIEW);

			expect(request).toStrictEqual({ id: "query", method: "DEFAULT", params: listDocumentsQuery });
		});
	});

	it("prepends the Workflows data providers to existing data handlers", () => {
		const existing: DataProvider = {
			name: "existing",
			canHandle: () => true,
			*provideData() {
				// not called by this test
			}
		};

		const cfg = withWorkflowsDataHandlers({ config: { dataHandlers: [existing] } });

		const names = (cfg.config.dataHandlers as DataProvider[]).map((dataProvider) => dataProvider.name);
		expect(names).toStrictEqual([
			"WorkflowsEnumeratedStringDataProvider",
			"WorkflowsOverviewEngineDataProvider",
			"existing"
		]);
	});

	describe("task form activities", () => {
		it("are not handled by the Workflows data providers if their scene has no overview", () => {
			const cfg = pipe({ config: {} }, overviewEngine, workflows);

			for (const operation of ["load", "save", "delete"] as const) {
				expect(findDataProvider(cfg, TASK_FORM, operation, "form")).toBeUndefined();
			}
		});

		it("are handled by the Workflows data providers if their scene directly contains an overview, as before", () => {
			const cfg = pipe({ config: {} }, overviewEngine, workflows);

			expect(findDataProvider(cfg, TASK_FORM)!.name).toBe("WorkflowsOverviewEngineDataProvider");
		});
	});

	it.each(["load", "delete"] as const)(
		"routes the %s operation of task lists to the Workflows and of other overviews to the Overview Engine data providers",
		(operation) => {
			const cfg = pipe({ config: {} }, overviewEngine, workflows);

			expect(findDataProvider(cfg, TASK_LIST, operation)!.name).toBe("WorkflowsOverviewEngineDataProvider");
			expect(findDataProvider(cfg, PERSON_OVERVIEW, operation)!.name).toBe("OverviewEngineDataProvider");
		}
	);
});
