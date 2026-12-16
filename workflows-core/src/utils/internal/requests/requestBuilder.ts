/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { type DocumentDto, TaskJsonRpc2Request } from "../../../task/index.js";

/**
 * Factory object for constructing typed JSON-RPC 2.0 request objects for the
 * Workflows backend operations.
 *
 * Each method produces a request conforming to one of the
 * {@link TaskJsonRpc2Request} interfaces, with `"jsonrpc": "2.0"` and the
 * correct `method` discriminant pre-filled.
 *
 * @example
 * ```typescript
 * import { RequestBuilder } from "@com.mgmtp.a12.workflows/workflows-core";
 *
 * const request = RequestBuilder.startProcess("req-1", "myProcess", "key-123");
 * // { jsonrpc: "2.0", method: "START_PROCESS", id: "req-1", params: { ... } }
 * ```
 */
export const RequestBuilder = {
	/**
	 * Creates a JSON-RPC 2.0 request to start a new BPMN process instance.
	 *
	 * @param id - The JSON-RPC request ID (string, number, or `null`).
	 * @param processDefinition - The key of the BPMN process definition (not the process definition ID).
	 * @param businessKey - Domain-specific business key for the new process instance. The backend requires it,
	 *   although the parameter is optional in TypeScript; a request without it is rejected.
	 * @param variables - Optional initial process variables.
	 */
	startProcess(
		id: string | number | null,
		processDefinition: string,
		businessKey?: string | undefined,
		variables?: DocumentDto | undefined
	): TaskJsonRpc2Request.StartProcessJsonRpc2Request {
		return {
			jsonrpc: "2.0",
			method: "START_PROCESS",
			id,
			params: {
				processDefinition: processDefinition,
				businessKey: businessKey,
				variables: variables
			}
		};
	},

	/**
	 * Creates a JSON-RPC 2.0 request to send a BPMN message to a running process.
	 *
	 * @param messageName - The BPMN message name as defined in the process model.
	 * @param businessKey - The business key of the target process instance.
	 * @param processInstanceId - Optional process instance ID when multiple
	 *   instances share the same business key.
	 * @param id - The JSON-RPC request ID (string, number, or `null`).
	 * @param payload - Optional document payload attached to the message.
	 */
	sendMessage(
		messageName: string,
		businessKey: string,
		processInstanceId: string | undefined,
		id: string | number | null,
		payload?: DocumentDto
	): TaskJsonRpc2Request.SendMessageJsonRpc2Request {
		return {
			jsonrpc: "2.0",
			method: "SEND_MESSAGE",
			id,
			params: {
				messageName: messageName,
				businessKey: businessKey,
				processInstanceId: processInstanceId,
				payload: payload
			}
		};
	},

	/**
	 * Creates a JSON-RPC 2.0 request to assign a workflow task to a specific user.
	 *
	 * @param id - The JSON-RPC request ID (string, number, or `null`).
	 * @param docRef - The document reference of the task to assign.
	 * @param assignee - The user ID or username to assign the task to.
	 */
	assignTask(id: string | number | null, docRef: string, assignee: string): TaskJsonRpc2Request.AssignJsonRpc2Request {
		return {
			jsonrpc: "2.0",
			method: "ASSIGN_TASK",
			id,
			params: {
				docRef: docRef,
				assignee: assignee
			}
		};
	},

	/**
	 * Creates a JSON-RPC 2.0 request to complete a workflow task.
	 *
	 * @param id - The JSON-RPC request ID (string, number, or `null`).
	 * @param docRef - The document reference of the task to complete.
	 */
	completeTask(id: string | number | null, docRef: string): TaskJsonRpc2Request.CompleteJsonRpc2Request {
		return {
			jsonrpc: "2.0",
			method: "COMPLETE_TASK",
			id,
			params: {
				docRef: docRef
			}
		};
	}
};
