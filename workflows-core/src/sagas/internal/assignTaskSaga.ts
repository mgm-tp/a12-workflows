/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { Action, AnyAction } from "typescript-fsa";
import { SagaIterator } from "redux-saga";
import { call, put } from "typed-redux-saga";

import { Activity } from "@com.mgmtp.a12.client/client-core/lib/core/activity/index.js";
import { ApplicationSaga } from "@com.mgmtp.a12.client/client-core/lib/core/application/index.js";
import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging/index.js";

import { WorkflowsActions } from "../../actions/index.js";
import { RequestBuilder } from "../../utils/index.js";
import { dispatchJsonRpcRequest } from "../../utils/internal/requests/requestUtils.js";

const logger = LoggerFactory.getLogger("assignTaskSaga");

export const assignTaskSaga: ApplicationSaga.Descriptor = {
	canHandle: (_: Activity.Descriptor, action: AnyAction) => {
		return WorkflowsActions.assignTask.started.match(action);
	},
	handle: function* (action: Action<WorkflowsActions.AssignTaskPayload>): SagaIterator<void> {
		logger.info("Handling matched Workflows/ASSIGN_TASK_STARTED action");
		logger.log(`Triggered by action: `, action);
		const { assignee, docRef } = action.payload;

		const assignTaskRequest = RequestBuilder.assignTask("TaskAssignOperation", docRef, assignee);
		try {
			yield* call(dispatchJsonRpcRequest, assignTaskRequest);
			yield* put(WorkflowsActions.assignTask.done({ params: action.payload, result: {} }));
			logger.log("Finished handling Workflows/ASSIGN_TASK_STARTED action.");
		} catch (error) {
			logger.error(`Error sending RPC request:`, assignTaskRequest);
			logger.error(error);
			yield* put(
				WorkflowsActions.assignTask.failed({
					params: assignTaskRequest.params,
					error: new Error(`Failed to assign assignee ${assignee} to task ${assignTaskRequest.id}.`)
				})
			);
		}
	}
};
