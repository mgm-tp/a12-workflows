/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { call, put, type SagaGenerator, select } from "typed-redux-saga";

import { Query, type SupportedRequest } from "@com.mgmtp.a12.dataservices/dataservices-access";
import { DocumentModel } from "@com.mgmtp.a12.kernel/kernel-md-facade";
import { ActivityActions, ActivitySelectors } from "@com.mgmtp.a12.client/client-core";
import {
	type BuildRequestsParams,
	DataOperation,
	type HandleResponsesParams,
	maybeAsyncFnWrapper,
	type OverviewEngineDataLoader,
	OverviewEngineFactories
} from "@com.mgmtp.a12.overviewengine/overviewengine-core";

import { CdmUtils } from "../../utils/internal/common/cdmUtils.js";
import { WorkflowsConstants } from "../../utils/index.js";
import { findPathToA12wfGroup } from "../../utils/internal/common/commonUtils.js";

/**
 * Creates the Workflows overview data loader on top of a base data loader.
 *
 * For task list activities (activity descriptor `view === WorkflowsConstants.TASK_LIST_VIEW`), `LIST_DOCUMENTS`
 * queries are extended with a constraint that only matches documents representing a live task, and the Workflows
 * fields required by the task list are projected. Afterwards, the (modified) requests are built by the base data
 * loader. For all other activities, the base data loader is used unchanged.
 *
 * @param baseDataLoader the data loader to delegate to, defaults to the Overview Engine's default data loader
 * @internal
 */
export function createWorkflowsDataLoader(
	baseDataLoader: OverviewEngineDataLoader = OverviewEngineFactories.dataLoader
): OverviewEngineDataLoader {
	function* baseBuildRequests(params: BuildRequestsParams): SagaGenerator<SupportedRequest[]> {
		return yield* call(maybeAsyncFnWrapper(baseDataLoader.buildRequests.bind(baseDataLoader)), params);
	}

	function* baseHandleResponses(params: HandleResponsesParams): SagaGenerator<DataOperation.ResultSet> {
		return yield* call(maybeAsyncFnWrapper(baseDataLoader.handleResponses.bind(baseDataLoader)), params);
	}

	return {
		*buildRequests(params: BuildRequestsParams): SagaGenerator<SupportedRequest[]> {
			const { activityId, queries, documentModel } = params;

			const canHandleActivity = yield* isTaskList(activityId);
			if (!canHandleActivity) {
				return yield* baseBuildRequests(params);
			}

			const modifiedQueries: DataOperation.Query[] = [];

			for (const query of queries) {
				if (!DataOperation.ListDocuments.Query.isAssignableFrom(query)) {
					modifiedQueries.push(query);
					continue;
				}

				let pathToA12wfGroup: string | undefined;
				const isCdm = CdmUtils.checkIfDocumentModelIsCDM(documentModel as DocumentModel);
				if (isCdm) {
					const rootDocumentModel = yield* CdmUtils.loadRootDocumentModelOfCDM(
						documentModel as DocumentModel,
						activityId
					);
					if (rootDocumentModel) {
						pathToA12wfGroup = findPathToA12wfGroup(rootDocumentModel);
					}
				} else {
					pathToA12wfGroup = findPathToA12wfGroup(documentModel as DocumentModel);
				}

				if (!pathToA12wfGroup) {
					const msg = `Could not find path to A12WF group in document model ${documentModel.header.id}.`;
					yield* put(ActivityActions.error({ operationType: "loading", activityId, error: msg }));
					return [];
				}

				const modifiedQuery = injectTaskIdNotEmptyConstraint(pathToA12wfGroup, query);
				modifiedQueries.push(modifiedQuery);
			}
			return yield* baseBuildRequests({ ...params, queries: modifiedQueries });
		},
		*handleResponses(params: HandleResponsesParams): SagaGenerator<DataOperation.ResultSet> {
			return yield* baseHandleResponses(params);
		}
	};
}

/**
 * The Workflows overview data loader based on the Overview Engine's default data loader.
 *
 * @internal
 */
export const workflowsDataLoader: OverviewEngineDataLoader = createWorkflowsDataLoader();

function* isTaskList(activityId: string): SagaGenerator<boolean> {
	const activityDescriptor = yield* select(
		ActivitySelectors.activityPropById(activityId, (activity) => activity.descriptor)
	);
	return activityDescriptor !== undefined && activityDescriptor.view === WorkflowsConstants.TASK_LIST_VIEW;
}

function injectTaskIdNotEmptyConstraint(pathToA12wfGroup: string, query: DataOperation.ListDocuments.Query) {
	const pathToA12wfWithSlashes = pathToA12wfGroup.split(".").join("/");

	const taskIdExistsConstraint: Query.Operator = {
		operator: Query.OPERATORS.NOT_OPERATOR,
		operand: {
			operator: Query.OPERATORS.UNDEFINED_MATCH_OPERATOR,
			field: `/${pathToA12wfWithSlashes}/Task/ID`
		}
	};

	const fieldsProjectionForWf = [
		`/${pathToA12wfWithSlashes}/Task/ID`,
		`/${pathToA12wfWithSlashes}/TaskDefinition/FormKey`
	];

	const modifiedQuery: DataOperation.Query = {
		...query,
		fields: query.fields === undefined ? undefined : [...query.fields, ...fieldsProjectionForWf],
		constraint: query.constraint
			? {
					operator: Query.OPERATORS.AND_OPERATOR,
					operands: [query.constraint, taskIdExistsConstraint]
				}
			: taskIdExistsConstraint
	};
	return modifiedQuery;
}
