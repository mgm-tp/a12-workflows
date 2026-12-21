/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { WorkflowsActions } from "../../actions/index.js";
import { sendMessageSaga } from "../../sagas/internal/sendMessageSaga.js";

import { testCanHandle, testNegativeResponse, testPositiveResponse } from "../testUtils/commonTests.js";
import { readFile } from "../testUtils/testUtils.js";

const action = WorkflowsActions.sendMessage;
const saga = sendMessageSaga;

const payloadString = readFile("../resources/actionPayloads/jsonrpc_send_message_payload.json");

const payload = JSON.parse(payloadString);

const startedAction = action.started(payload);

const failedAction = action.failed({
	params: payload,
	error: new Error("someError")
});

describe("Send message saga ...", () => {
	describe("canHandle...", () => {
		testCanHandle(saga, [startedAction]);
	});

	describe("handle ...", () => {
		describe.each([
			["someId", "someBusinessKey"],
			["someId", undefined],
			[undefined, "someBusinessKey"],
			[undefined, undefined]
		])(
			"test positive and negative responses with processInstanceId %s and businessKey %s",
			(processInstanceId?: string, businessKey?: string) => {
				payload.processInstanceId = processInstanceId;
				payload.businessKey = businessKey;

				testPositiveResponse(saga, startedAction, action.done({ params: startedAction.payload, result: {} }));
				testNegativeResponse(saga, startedAction, failedAction);
			}
		);
	});
});
