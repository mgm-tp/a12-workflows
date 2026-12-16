/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { WorkflowsActions } from "../../actions/index.js";
import { startProcessSaga } from "../../sagas/internal/startProcessSaga.js";

import { testCanHandle, testNegativeResponse, testPositiveResponse } from "../testUtils/commonTests.js";
import { readFile } from "../testUtils/testUtils.js";

const action = WorkflowsActions.startProcess;
const saga = startProcessSaga;

const payloadString = readFile("../resources/actionPayloads/jsonrpc_assign_task_payload.json");

const payload = JSON.parse(payloadString);

const startedAction = action.started(payload);

const failedAction = action.failed({ params: payload, error: new Error("someError") });

describe("Start process saga ...", () => {
	describe("canHandle...", () => {
		testCanHandle(saga, [startedAction]);
	});

	describe("handle ...", () => {
		testPositiveResponse(saga, startedAction, action.done({ params: startedAction.payload, result: {} }));
		testNegativeResponse(saga, startedAction, failedAction);
	});
});
