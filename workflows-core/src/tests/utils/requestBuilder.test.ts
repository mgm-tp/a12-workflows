/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { TaskJsonRpc2Request } from "../../task/index.js";
import { RequestBuilder } from "../../utils/index.js";

import { readFile } from "../testUtils/testUtils.js";

import AssignJsonRpc2Request = TaskJsonRpc2Request.AssignJsonRpc2Request;
import CompleteJsonRpc2Request = TaskJsonRpc2Request.CompleteJsonRpc2Request;
import SendMessageJsonRpc2Request = TaskJsonRpc2Request.SendMessageJsonRpc2Request;
import StartProcessJsonRpc2Request = TaskJsonRpc2Request.StartProcessJsonRpc2Request;

const assignTaskRequestString = readFile("../resources/requests/jsonrpc_assign_task_request.json");

const assignTaskRequestObject: AssignJsonRpc2Request = JSON.parse(assignTaskRequestString);

const completeTaskRequestString = readFile("../resources/requests/jsonrpc_complete_task_request.json");

const completeTaskRequestObject: CompleteJsonRpc2Request = JSON.parse(completeTaskRequestString);

const sendMessageRequestString = readFile("../resources/requests/jsonrpc_send_message_request.json");

const sendMessageRequestObject: SendMessageJsonRpc2Request = JSON.parse(sendMessageRequestString);

const startProcessRequestString = readFile("../resources/requests/jsonrpc_start_process_request.json");

const startProcessRequestObject: StartProcessJsonRpc2Request = JSON.parse(startProcessRequestString);

describe("RequestBuilder ... ", () => {
	it("builds assign task requests correctly", () => {
		const req = RequestBuilder.assignTask(
			assignTaskRequestObject.id,
			assignTaskRequestObject.params.docRef,
			assignTaskRequestObject.params.assignee
		);
		expect(req).toEqual(assignTaskRequestObject);
	});

	it("builds complete task requests correctly", () => {
		const req = RequestBuilder.completeTask(completeTaskRequestObject.id, completeTaskRequestObject.params.docRef);
		expect(req).toEqual(completeTaskRequestObject);
	});

	it.each([
		["someBusinessKey", "someId"],
		["someBusinessKey", undefined]
	])(
		`builds send message requests correctly with businessKey %s and processInstanceId %s`,
		(businessKey: string, processInstanceId?: string) => {
			sendMessageRequestObject.params.processInstanceId = processInstanceId;
			sendMessageRequestObject.params.businessKey = businessKey;

			const req = RequestBuilder.sendMessage(
				sendMessageRequestObject.params.messageName,
				sendMessageRequestObject.params.businessKey,
				sendMessageRequestObject.params.processInstanceId,
				sendMessageRequestObject.id,
				sendMessageRequestObject.params.payload
			);
			expect(req).toEqual(sendMessageRequestObject);
		}
	);

	it("builds start process requests correctly", () => {
		const req = RequestBuilder.startProcess(
			startProcessRequestObject.id,
			startProcessRequestObject.params.processDefinition,
			startProcessRequestObject.params.businessKey,
			startProcessRequestObject.params.variables
		);
		expect(req).toEqual(startProcessRequestObject);
	});
});
