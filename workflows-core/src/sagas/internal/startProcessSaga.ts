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

const logger = LoggerFactory.getLogger("startProcessSaga");

export const startProcessSaga: ApplicationSaga.Descriptor = {
	canHandle: (_: Activity.Descriptor, action: AnyAction) => {
		return WorkflowsActions.startProcess.started.match(action);
	},
	handle: function* (action: Action<WorkflowsActions.StartProcessPayload>): SagaIterator<void> {
		logger.info("Handling matched Workflows/START_PROCESS_STARTED action");
		logger.log(`Triggered by action: `, action);
		const { processDefinition, businessKey, variables } = action.payload;
		const startProcessRequest = RequestBuilder.startProcess("startProcess", processDefinition, businessKey, variables);
		try {
			yield* call(dispatchJsonRpcRequest, startProcessRequest);
			yield* put(
				WorkflowsActions.startProcess.done({
					params: action.payload,
					result: {}
				})
			);
		} catch (error) {
			logger.error(`Error sending RPC request:`, startProcessRequest);
			logger.error(error);
			yield* put(
				WorkflowsActions.startProcess.failed({
					params: action.payload,
					error: new Error(`Failed to start process ${startProcessRequest.id}.`)
				})
			);
		}
		logger.log("Finished handling Workflows/START_PROCESS_STARTED action");
	}
};
