/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { call, put, type SagaGenerator } from "typed-redux-saga";

import type { Action, AnyAction } from "@com.mgmtp.a12.client/typescript-fsa-redux-5-compat";
import { Activity, type ApplicationSaga } from "@com.mgmtp.a12.client/client-core";
import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging";

import { WorkflowsActions } from "../../actions/index.js";
import { RequestBuilder } from "../../utils/index.js";
import { dispatchJsonRpcRequest } from "../../utils/internal/requests/requestUtils.js";

const logger = LoggerFactory.getLogger("sendMessageSaga");

export const sendMessageSaga: ApplicationSaga.Descriptor = {
	canHandle: (_: Activity.Descriptor, action: AnyAction) => {
		return WorkflowsActions.sendMessage.started.match(action);
	},
	handle: function* (action: Action<WorkflowsActions.SendMessagePayload>): SagaGenerator<void> {
		logger.info("Handling matched Workflows/SEND_MESSAGE_STARTED action");
		logger.log(`Triggered by action: `, action);
		const { eventName, processInstanceId, payload, businessKey } = action.payload;
		const sendMessageRequest = RequestBuilder.sendMessage(
			eventName,
			businessKey,
			processInstanceId,
			"sendMessage",
			payload
		);
		try {
			yield* call(dispatchJsonRpcRequest, sendMessageRequest);
			yield* put(WorkflowsActions.sendMessage.done({ params: action.payload, result: {} }));
		} catch (error) {
			logger.error(`Error sending RPC request:`, sendMessageRequest);
			logger.error(error);
			yield* put(
				WorkflowsActions.sendMessage.failed({
					params: action.payload,
					error: new Error(`Failed to send message for process ${processInstanceId}.`)
				})
			);
		}
		logger.log("Finished handling Workflows/SEND_MESSAGE_STARTED action");
	}
};
