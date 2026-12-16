/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { afterEach, beforeEach, vi } from "vitest";
import { expectSaga } from "redux-saga-test-plan";
import { applyMiddleware, legacy_createStore as createStore, type UnknownAction } from "redux";
import createSagaMiddleware from "redux-saga";
import { all, call } from "redux-saga/effects";

import { Activity, ApplicationModel, ModelActions } from "@com.mgmtp.a12.client/client-core";
import { type LoggingStrategy, Settings } from "@com.mgmtp.a12.utils/utils-logging";

import { adaptAppModelSaga } from "../../sagas/internal/adaptAppModelSaga.js";
import { WorkflowsActions } from "../../actions/index.js";
import { WorkflowsConstants } from "../../utils/internal/constants.js";

import { createActivity } from "../testUtils/testUtils.js";
import { testCanHandle } from "../testUtils/commonTests.js";

type Scene = ApplicationModel.Scene;
type Flow = ApplicationModel.Flow;
type Module = ApplicationModel.Module;

const saga = adaptAppModelSaga;

const FORM_COMPONENT = "FormEngine";
const TASK_LIST_VIEW = WorkflowsConstants.TASK_LIST_VIEW;

function taskListScene(name: string, model: string, priorScene?: string): Scene {
	return {
		name,
		priorScene,
		matchConditions: [
			{ key: "view", mustEqual: TASK_LIST_VIEW },
			{ key: "model", mustEqual: model },
			{ key: "instance", isSet: false }
		],
		sceneChange: { onEnter: [{ type: "VIEW_ADD", name: "OverviewEngine" }] }
	};
}

function modeledFormScene(name: string, model: string, priorScene?: string): Scene {
	return {
		name,
		priorScene,
		matchConditions: [
			{ key: "model", mustEqual: model },
			{ key: "instance", isSet: true }
		]
	};
}

function otherScene(name: string, key: string): Scene {
	return { name, matchConditions: [{ key, mustEqual: "someValue" }] };
}

function flow(name: string, ...scenes: Scene[]): Flow {
	return { name, scenes };
}

function module(name: string, ...flows: Flow[]): Module {
	return { name, flows } as unknown as Module;
}

function appModel(...modules: Module[]): ApplicationModel {
	return {
		header: { id: "someAppModel" },
		content: { modules, defaultRegion: [] }
	} as unknown as ApplicationModel;
}

function taskDocuments(model: string, ...formKeys: string[]): Activity.Data.Document[] {
	return formKeys.map((formKey, i) => ({
		id: `${model}/${i}`,
		modelId: model,
		A12WF: { TaskDefinition: { FormKey: formKey } }
	}));
}

function taskListActivity(
	id: string,
	model: string,
	documents: ReadonlyArray<Activity.Data.Document | object>,
	initiatingActivityId?: string
): Activity {
	return createActivity({
		id,
		descriptor: { view: TASK_LIST_VIEW, model },
		initiatingActivityId,
		activityDataHolder: { loadingState: "loaded", data: { documents } }
	});
}

function state(model: ApplicationModel, ...activities: Activity[]) {
	return {
		activities: Object.fromEntries(activities.map((activity) => [activity.id, activity])),
		models: { applicationModel: model, models: {} }
	};
}

function adaptAction(activityId: string, flowName: string = WorkflowsConstants.TASK_LIST_FLOW_NAME) {
	return WorkflowsActions.adaptAppModel({ activityId, flowName, formComponentName: FORM_COMPONENT }, {});
}

async function runSaga(
	model: ApplicationModel,
	activities: Activity[],
	activityId: string,
	flowName?: string
): Promise<ApplicationModel[]> {
	const result = await expectSaga(saga.handle, adaptAction(activityId, flowName))
		.withState(state(model, ...activities))
		.run();
	return (result.effects.put ?? [])
		.map((effect) => effect.payload.action)
		.filter((action) => ModelActions.setApplicationModel.match(action))
		.map((action) => action.payload.model);
}

function sceneNames(model: ApplicationModel, moduleName: string, flowName: string): string[] {
	const targetModule = model.content.modules.find((m) => m.name === moduleName);
	const targetFlow = targetModule?.flows.find((f) => f.name === flowName);
	return targetFlow?.scenes.map((s) => s.name) ?? [];
}

function generatedScene(model: ApplicationModel, moduleName: string, flowName: string, formKey: string) {
	const targetModule = model.content.modules.find((m) => m.name === moduleName);
	const targetFlow = targetModule?.flows.find((f) => f.name === flowName);
	return targetFlow?.scenes.find((s) => s.name === `_generated_${formKey}Scene`);
}

describe("Adapt app model saga ...", () => {
	const warnings: unknown[][] = [];

	beforeEach(() => {
		warnings.length = 0;
		const captureWarnings: LoggingStrategy = {
			digest: (namespace, level, date, ...messages) => {
				if (namespace === "adaptAppModelSaga" && level === "warn") {
					warnings.push(messages);
				}
			}
		};
		Settings.LogStrategy = captureWarnings;
	});

	afterEach(() => {
		Settings.resetLogStrategy();
		vi.restoreAllMocks();
	});

	describe("canHandle...", () => {
		testCanHandle(saga, [adaptAction("someActivity")]);
	});

	describe("handle", () => {
		it("adds the generated scenes to the flow named TaskFlow hosting the task list scene", async () => {
			const model = appModel(
				module("someModule", flow("TaskFlow", otherScene("firstScene", "firstKey"), taskListScene("taskList", "Order")))
			);
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA", "FormB"));

			const [updated, ...more] = await runSaga(model, [activity], activity.id);

			expect(more).toHaveLength(0);
			expect(sceneNames(updated, "someModule", "TaskFlow")).toStrictEqual([
				"firstScene",
				"taskList",
				"_generated_FormAScene",
				"_generated_FormBScene"
			]);
			expect(generatedScene(updated, "someModule", "TaskFlow", "FormA")).toStrictEqual({
				name: "_generated_FormAScene",
				description: "Scene for FormA",
				matchConditions: [
					{ key: "model", mustEqual: "Order" },
					{ key: "instance", isSet: true },
					{ key: "formKey", mustEqual: "FormA" }
				],
				sceneChange: {
					onEnter: [
						{
							type: "VIEW_ADD",
							name: FORM_COMPONENT,
							constraints: { type: "MasterDetail" },
							models: [{ modelType: "form", name: "FormA", documentModel: "Order" }]
						}
					]
				}
			});
			expect(warnings).toHaveLength(0);
		});

		it("adds the generated scenes to the flow hosting the task list scene regardless of its name", async () => {
			const model = appModel(
				module(
					"someModule",
					flow("MainFlow", otherScene("firstScene", "firstKey")),
					flow("Inbox", taskListScene("taskList", "Order"))
				)
			);
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA"));

			const [updated] = await runSaga(model, [activity], activity.id);

			expect(sceneNames(updated, "someModule", "Inbox")).toStrictEqual(["taskList", "_generated_FormAScene"]);
			expect(sceneNames(updated, "someModule", "MainFlow")).toStrictEqual(["firstScene"]);
			expect(warnings).toHaveLength(0);
		});

		it("keeps adding the generated scenes to a flow named TaskFlow that does not host the task list scene", async () => {
			const model = appModel(
				module("someModule", flow("TaskFlow", otherScene("firstScene", "firstKey"))),
				module("otherModule", flow("Inbox", taskListScene("taskList", "Order")))
			);
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA"));

			const [updated] = await runSaga(model, [activity], activity.id);

			expect(sceneNames(updated, "someModule", "TaskFlow")).toStrictEqual(["firstScene", "_generated_FormAScene"]);
			expect(sceneNames(updated, "otherModule", "Inbox")).toStrictEqual(["taskList"]);
		});

		it("keeps adding the generated scenes of all task lists to the first flow named TaskFlow", async () => {
			const model = appModel(
				module("orders", flow("TaskFlow", taskListScene("orderTasks", "Order"))),
				module("invoices", flow("TaskFlow", taskListScene("invoiceTasks", "Invoice")))
			);
			const orderTasks = taskListActivity("orderTasks", "Order", taskDocuments("Order", "OrderForm"));
			const invoiceTasks = taskListActivity("invoiceTasks", "Invoice", taskDocuments("Invoice", "InvoiceForm"));

			const [afterOrders] = await runSaga(model, [orderTasks, invoiceTasks], orderTasks.id);
			const [afterInvoices] = await runSaga(afterOrders, [orderTasks, invoiceTasks], invoiceTasks.id);

			expect(sceneNames(afterInvoices, "orders", "TaskFlow")).toStrictEqual([
				"orderTasks",
				"_generated_OrderFormScene",
				"_generated_InvoiceFormScene"
			]);
			expect(sceneNames(afterInvoices, "invoices", "TaskFlow")).toStrictEqual(["invoiceTasks"]);
		});

		it("adds the generated scenes of each task list to the flow hosting it if there is no flow named TaskFlow", async () => {
			const model = appModel(
				module("orders", flow("OrderFlow", taskListScene("orderTasks", "Order"))),
				module("invoices", flow("InvoiceFlow", taskListScene("invoiceTasks", "Invoice")))
			);
			const orderTasks = taskListActivity("orderTasks", "Order", taskDocuments("Order", "OrderForm"));
			const invoiceTasks = taskListActivity("invoiceTasks", "Invoice", taskDocuments("Invoice", "InvoiceForm"));

			const [afterOrders] = await runSaga(model, [orderTasks, invoiceTasks], orderTasks.id);
			const [afterInvoices] = await runSaga(afterOrders, [orderTasks, invoiceTasks], invoiceTasks.id);

			expect(sceneNames(afterInvoices, "orders", "OrderFlow")).toStrictEqual([
				"orderTasks",
				"_generated_OrderFormScene"
			]);
			expect(sceneNames(afterInvoices, "invoices", "InvoiceFlow")).toStrictEqual([
				"invoiceTasks",
				"_generated_InvoiceFormScene"
			]);
		});

		it("does not generate a scene that would shadow a modeled form scene if there is no flow named TaskFlow", async () => {
			const model = appModel(
				module("orders", flow("Inbox", taskListScene("taskList", "Order"))),
				module("forms", flow("Forms", modeledFormScene("orderForm", "Order")))
			);
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA"));

			const updates = await runSaga(model, [activity], activity.id);

			expect(updates).toHaveLength(0);
			expect(warnings).toHaveLength(0);
		});

		it("evaluates prior scenes of modeled form scenes against the task list activity", async () => {
			const model = appModel(
				module(
					"orders",
					flow("Inbox", taskListScene("taskList", "Order")),
					flow(
						"Forms",
						taskListScene("formsTaskList", "Order"),
						modeledFormScene("orderForm", "Order", "formsTaskList"),
						modeledFormScene("invoiceForm", "Invoice", "formsTaskList")
					)
				)
			);
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA"));
			const invoiceActivity = taskListActivity("invoiceList", "Invoice", taskDocuments("Invoice", "FormB"));
			const unrelatedModel = appModel(
				module("orders", flow("Inbox", taskListScene("invoiceList", "Invoice"))),
				module("forms", flow("Forms", otherScene("start", "page"), modeledFormScene("invoiceForm", "Invoice", "start")))
			);

			const orderUpdates = await runSaga(model, [activity], activity.id);
			const [invoiceUpdate] = await runSaga(unrelatedModel, [invoiceActivity], invoiceActivity.id);

			expect(orderUpdates).toHaveLength(0);
			expect(sceneNames(invoiceUpdate, "orders", "Inbox")).toStrictEqual(["invoiceList", "_generated_FormBScene"]);
		});

		it("evaluates modeled form scenes against the model of the task document like opening a task does", async () => {
			const model = appModel(
				module("orders", flow("Inbox", taskListScene("taskList", "Order"))),
				module("forms", flow("Forms", modeledFormScene("expressOrderForm", "ExpressOrder")))
			);
			const documents = [
				{ id: "ExpressOrder/1", modelId: "ExpressOrder", A12WF: { TaskDefinition: { FormKey: "FormA" } } }
			];
			const activity = taskListActivity("taskList", "Order", documents);

			const updates = await runSaga(model, [activity], activity.id);

			expect(updates).toHaveLength(0);
		});

		it("generates the scenes of task forms that no modeled scene shows if there is no flow named TaskFlow", async () => {
			const model = appModel(
				module("orders", flow("Inbox", taskListScene("taskList", "Order"))),
				module("forms", flow("Forms", modeledFormScene("invoiceForm", "Invoice")))
			);
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA"));

			const [updated] = await runSaga(model, [activity], activity.id);

			expect(sceneNames(updated, "orders", "Inbox")).toStrictEqual(["taskList", "_generated_FormAScene"]);
		});

		it("keeps generating the scenes into a flow named TaskFlow even if a modeled scene shows the task forms", async () => {
			const model = appModel(
				module("orders", flow("TaskFlow", taskListScene("taskList", "Order"))),
				module("forms", flow("Forms", modeledFormScene("orderForm", "Order")))
			);
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA"));

			const [updated] = await runSaga(model, [activity], activity.id);

			expect(sceneNames(updated, "orders", "TaskFlow")).toStrictEqual(["taskList", "_generated_FormAScene"]);
		});

		it("resolves the task list scene including prior scenes like client-core does", async () => {
			const model = appModel(
				module(
					"someModule",
					flow("Elsewhere", otherScene("other", "otherPage"), taskListScene("wrongPrior", "Order", "other")),
					flow("Dashboard", otherScene("home", "page"), taskListScene("embeddedTaskList", "Order", "home"))
				)
			);
			const home = createActivity({ id: "home", descriptor: { page: "someValue" } });
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA"), home.id);

			const [updated] = await runSaga(model, [home, activity], activity.id);

			expect(sceneNames(updated, "someModule", "Dashboard")).toStrictEqual([
				"home",
				"embeddedTaskList",
				"_generated_FormAScene"
			]);
			expect(sceneNames(updated, "someModule", "Elsewhere")).toStrictEqual(["other", "wrongPrior"]);
		});

		it("adds the generated scenes to the first flow named TaskFlow if no scene hosts the task list", async () => {
			const model = appModel(
				module("someModule", flow("MainFlow", otherScene("firstScene", "firstKey"))),
				module("otherModule", flow(WorkflowsConstants.TASK_LIST_FLOW_NAME, otherScene("secondScene", "secondKey")))
			);
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA"));

			const [updated] = await runSaga(model, [activity], activity.id);

			expect(sceneNames(updated, "otherModule", "TaskFlow")).toStrictEqual(["secondScene", "_generated_FormAScene"]);
			expect(warnings).toHaveLength(0);
		});

		it("adds the generated scenes to the flow with an explicitly given name", async () => {
			const model = appModel(
				module(
					"someModule",
					flow("TaskFlow", taskListScene("taskList", "Order")),
					flow("someFlow", otherScene("firstScene", "firstKey"))
				)
			);
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA"));

			const [updated] = await runSaga(model, [activity], activity.id, "someFlow");

			expect(sceneNames(updated, "someModule", "someFlow")).toStrictEqual(["firstScene", "_generated_FormAScene"]);
			expect(sceneNames(updated, "someModule", "TaskFlow")).toStrictEqual(["taskList"]);
		});

		it("logs a warning and leaves the application model unchanged if no flow can host the scenes", async () => {
			const model = appModel(module("someModule", flow("MainFlow", otherScene("firstScene", "firstKey"))));
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA"));

			const updates = await runSaga(model, [activity], activity.id);

			expect(updates).toHaveLength(0);
			expect(warnings).toHaveLength(1);
			expect(String(warnings[0][0])).toContain('task list of model "Order"');
			expect(String(warnings[0][0])).toContain('no flow named "TaskFlow"');
		});

		it("adds one scene per form key and skips scenes whose name exists in any flow", async () => {
			const model = appModel(
				module("someModule", flow("Inbox", taskListScene("taskList", "Order"))),
				module("otherModule", flow("Modeled", otherScene("_generated_FormAScene", "formKey")))
			);
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA", "FormB", "FormB"));

			const [updated] = await runSaga(model, [activity], activity.id);

			expect(sceneNames(updated, "someModule", "Inbox")).toStrictEqual(["taskList", "_generated_FormBScene"]);
			expect(sceneNames(updated, "otherModule", "Modeled")).toStrictEqual(["_generated_FormAScene"]);
		});

		it("does not dispatch SET_APPLICATION_MODEL if all scenes already exist", async () => {
			const model = appModel(module("someModule", flow("TaskFlow", taskListScene("taskList", "Order"))));
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA"));

			const [updated] = await runSaga(model, [activity], activity.id);
			const updates = await runSaga(updated, [activity], activity.id);

			expect(updates).toHaveLength(0);
		});

		it("does not modify the application model in the store", async () => {
			const model = appModel(module("someModule", flow("TaskFlow", taskListScene("taskList", "Order"))));
			const snapshot = structuredClone(model);
			const activity = taskListActivity("taskList", "Order", taskDocuments("Order", "FormA"));

			const [updated] = await runSaga(model, [activity], activity.id);

			expect(model).toStrictEqual(snapshot);
			expect(updated).not.toBe(model);
		});

		it("keeps the generated scenes of all task lists handled in the same dispatch", () => {
			const model = appModel(
				module(
					"someModule",
					flow("TaskFlow", taskListScene("orderTasks", "Order"), taskListScene("invoiceTasks", "Invoice"))
				)
			);
			const orderTasks = taskListActivity("orderTasks", "Order", taskDocuments("Order", "OrderForm"));
			const invoiceTasks = taskListActivity("invoiceTasks", "Invoice", taskDocuments("Invoice", "InvoiceForm"));
			const reducer = (current = state(model, orderTasks, invoiceTasks), action: UnknownAction) =>
				ModelActions.setApplicationModel.match(action)
					? { ...current, models: { ...current.models, applicationModel: action.payload.model } }
					: current;
			const sagaMiddleware = createSagaMiddleware();
			const store = createStore(reducer, applyMiddleware(sagaMiddleware));

			// Both runs select the application model before the put of the first one is processed.
			sagaMiddleware.run(function* () {
				yield all([call(saga.handle, adaptAction(orderTasks.id)), call(saga.handle, adaptAction(invoiceTasks.id))]);
			});

			expect(sceneNames(store.getState().models.applicationModel, "someModule", "TaskFlow")).toStrictEqual([
				"orderTasks",
				"invoiceTasks",
				"_generated_OrderFormScene",
				"_generated_InvoiceFormScene"
			]);
		});

		it("reads the form key from nested A12WF metadata", async () => {
			const model = appModel(module("someModule", flow("TaskFlow", taskListScene("taskList", "Order"))));
			const documents = [
				{
					id: "someId",
					modelId: "Order",
					person: { name: "someName", A12WF: { TaskDefinition: { FormKey: "NestedForm" } } }
				}
			];
			const activity = taskListActivity("taskList", "Order", documents);

			const [updated] = await runSaga(model, [activity], activity.id);

			expect(sceneNames(updated, "someModule", "TaskFlow")).toContain("_generated_NestedFormScene");
		});

		it("dispatches nothing and does not warn for an empty task list", async () => {
			const model = appModel(module("someModule", flow("MainFlow")));
			const activity = taskListActivity("taskList", "Order", []);

			const updates = await runSaga(model, [activity], activity.id);

			expect(updates).toHaveLength(0);
			expect(warnings).toHaveLength(0);
		});
	});
});
