/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { JsonRpc2Request } from "@com.mgmtp.a12.dataservices/dataservices-access/lib/json-rpc/index.js";

/**
 * Represents an arbitrary JSON-serialisable document payload used as process
 * variables or message body in Workflows JSON-RPC requests.
 */
export type DocumentDto = object;

/**
 * Union type of all JSON-RPC 2.0 request shapes recognised by the Workflows
 * backend. Use {@link TaskJsonRpc2Request.isInstance} to narrow an unknown
 * object to this type at runtime.
 */
export type TaskJsonRpc2RequestType =
	| TaskJsonRpc2Request.CompleteJsonRpc2Request
	| TaskJsonRpc2Request.AssignJsonRpc2Request
	| TaskJsonRpc2Request.SendMessageJsonRpc2Request
	| TaskJsonRpc2Request.StartProcessJsonRpc2Request;

/**
 * Namespace containing JSON-RPC 2.0 request interfaces and a type-guard for
 * the Workflows backend operations (complete task, assign task, send message,
 * start process).
 *
 * Use {@link RequestBuilder} to construct instances of these request objects
 * without having to assemble the raw JSON-RPC envelope manually.
 *
 * @example
 * ```typescript
 * import { TaskJsonRpc2Request } from "@com.mgmtp.a12.workflows/workflows-core";
 *
 * if (TaskJsonRpc2Request.isInstance(rpcPayload)) {
 *   // rpcPayload is now typed as TaskJsonRpc2RequestType
 * }
 * ```
 */
export namespace TaskJsonRpc2Request {
	/**
	 * Returns `true` when `obj` is a JSON-RPC 2.0 request with a Workflows
	 * method name (`COMPLETE_TASK`, `ASSIGN_TASK`, `SEND_MESSAGE`, or `START_PROCESS`).
	 *
	 * @param obj - The object to test.
	 * @returns `true` if `obj` is a {@link TaskJsonRpc2RequestType}.
	 */
	export function isInstance(obj: object): obj is TaskJsonRpc2RequestType {
		const taskDocumentRpcMethods = ["COMPLETE_TASK", "ASSIGN_TASK", "SEND_MESSAGE", "START_PROCESS"];
		return JsonRpc2Request.isInstance(obj) && taskDocumentRpcMethods.some((op) => op === obj.method);
	}

	/**
	 * JSON-RPC 2.0 request for completing a workflow task.
	 *
	 * Construct instances via {@link RequestBuilder.completeTask}.
	 */
	export interface CompleteJsonRpc2Request extends JsonRpc2Request {
		readonly method: "COMPLETE_TASK";
		readonly params: {
			docRef: string;
		};
	}

	/**
	 * JSON-RPC 2.0 request for assigning a workflow task to a specific user.
	 *
	 * Construct instances via {@link RequestBuilder.assignTask}.
	 */
	export interface AssignJsonRpc2Request extends JsonRpc2Request {
		readonly method: "ASSIGN_TASK";
		readonly params: {
			docRef: string;
			assignee: string;
		};
	}

	/**
	 * JSON-RPC 2.0 request for sending a BPMN message to a running process.
	 *
	 * Construct instances via {@link RequestBuilder.sendMessage}.
	 */
	export interface SendMessageJsonRpc2Request extends JsonRpc2Request {
		readonly method: "SEND_MESSAGE";
		readonly params: {
			messageName: string;
			businessKey: string;
			/** Additional correlation criterion when several instances share the business key. */
			processInstanceId: string | undefined;
			payload?: DocumentDto;
		};
	}

	/**
	 * JSON-RPC 2.0 request for starting a new BPMN process instance.
	 *
	 * Construct instances via {@link RequestBuilder.startProcess}.
	 */
	export interface StartProcessJsonRpc2Request extends JsonRpc2Request {
		readonly method: "START_PROCESS";
		readonly params: {
			processDefinition: string;
			businessKey?: string;
			variables?: DocumentDto;
		};
	}
}
