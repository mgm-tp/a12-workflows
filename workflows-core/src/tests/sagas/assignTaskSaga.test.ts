/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { expectSaga } from "redux-saga-test-plan";
import { call } from "redux-saga-test-plan/matchers.js";

import { WorkflowsActions } from "../../actions/index.js";
import { assignTaskSaga } from "../../sagas/internal/assignTaskSaga.js";
import { dispatchJsonRpcRequest } from "../../utils/internal/requests/requestUtils.js";

import { testCanHandle, testNegativeResponse, testPositiveResponse } from "../testUtils/commonTests.js";
import { readFile } from "../testUtils/testUtils.js";

const action = WorkflowsActions.assignTask;
const saga = assignTaskSaga;

const requestString = readFile("../resources/requests/jsonrpc_assign_task_request.json");

const requestStringNoAssignee = readFile("../resources/requests/jsonrpc_assign_task_request_no_assignee.json");

const payloadString = readFile("../resources/actionPayloads/jsonrpc_assign_task_payload.json");

const payload = JSON.parse(payloadString);
const expectedRequest = JSON.parse(requestString);
const expectedRequestWithEmptyAssignee = JSON.parse(requestStringNoAssignee);

const startedAction = action.started(payload);

const failedAction = action.failed({
	params: payload,
	error: new Error("someError")
});

const positiveResponse = {
	ok: true
};

describe("Assign task saga ...", () => {
	describe("canHandle...", () => {
		testCanHandle(saga, [startedAction]);
	});

	describe("handle ...", () => {
		testPositiveResponse(saga, startedAction, action.done({ params: startedAction.payload, result: {} }));
		testNegativeResponse(saga, startedAction, failedAction);
	});

	it("dispatches RPC request with the given assignee", () => {
		const modifiedAction = JSON.parse(JSON.stringify(startedAction));

		return expectSaga(saga.handle, modifiedAction)
			.provide([[call.fn(dispatchJsonRpcRequest), positiveResponse]])
			.call(dispatchJsonRpcRequest, expectedRequest)
			.run();
	});

	it("accepts empty string to unassign a task", () => {
		const modifiedAction = JSON.parse(JSON.stringify(startedAction));
		modifiedAction.payload.assignee = "";

		return expectSaga(saga.handle, modifiedAction)
			.provide([[call.fn(dispatchJsonRpcRequest), positiveResponse]])
			.call(dispatchJsonRpcRequest, expectedRequestWithEmptyAssignee)
			.run();
	});
});
