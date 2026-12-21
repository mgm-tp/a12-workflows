/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { call, put, type SagaGenerator, select } from "typed-redux-saga";

import { Query } from "@com.mgmtp.a12.dataservices/dataservices-access/lib/query/index.js";
import { DocumentModel } from "@com.mgmtp.a12.kernel/kernel-md-facade/lib/main/js/api.js";
import { ActivityActions, ActivitySelectors } from "@com.mgmtp.a12.client/client-core/lib/core/activity/index.js";
import {
	DataOperation,
	OverviewEngineDataLoader,
	OverviewEngineFactories,
	ProvideDataParams,
	ProvideDataResults
} from "@com.mgmtp.a12.overviewengine/overviewengine-core/lib/main/client-extensions/index.js";

import { CdmUtils } from "../utils/internal/common/cdmUtils.js";
import { WorkflowsConstants } from "../utils/constants.js";
import { findPathToA12wfGroup } from "../utils/internal/common/index.js";

/** @internal */
export const workflowsDataLoader: OverviewEngineDataLoader = {
	*provideData(params: ProvideDataParams): ProvideDataResults {
		const { activityId, queries, documentModel } = params;

		const canHandleActivity = yield* isTaskList(activityId);
		if (!canHandleActivity) {
			return yield* call(OverviewEngineFactories.dataLoader.provideData, params);
		}

		const modifiedQueries: DataOperation.Query[] = [];

		for (const query of queries) {
			if (!DataOperation.ListDocuments.Query.isAssignableFrom(query)) {
				return { queryResults: [] };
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
				return { queryResults: [] };
			}

			const modifiedQuery = injectTaskIdNotEmptyConstraint(pathToA12wfGroup, query);
			modifiedQueries.push(modifiedQuery);
		}

		return yield* call(OverviewEngineFactories.dataLoader.provideData, {
			...params,
			queries: modifiedQueries
		});
	}
};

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
