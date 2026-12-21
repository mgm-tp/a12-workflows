/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { call, SagaGenerator, select } from "typed-redux-saga";

import {
	ConnectorLocator,
	RestRequestPayload,
	RestServerConnector
} from "@com.mgmtp.a12.utils/utils-connector/lib/main/index.js";
import { JsonRpc2Request, JsonRpc2Response, JsonRpc2ResponseOK } from "@com.mgmtp.a12.dataservices/dataservices-access";
import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging";
import { LocaleSelectors } from "@com.mgmtp.a12.client/client-core/lib/core/locale/index.js";

const logger = LoggerFactory.getLogger("requestUtils");

export function* dispatchJsonRpcRequests(jsonRpcRequests: JsonRpc2Request[]): SagaGenerator<JsonRpc2ResponseOK[]> {
	const request = JsonRpc2Request.build(jsonRpcRequests);
	const locale = yield* select(LocaleSelectors.locale());
	const requestWithHeaders: typeof request = {
		...request,
		customHeaders: [...(request.customHeaders ?? []), ["Accept-Language", locale.language]]
	};

	const data = yield* call(sendRequest, requestWithHeaders);
	logger.log(`Retrieved response data:`, data);

	if (JsonRpc2Response.hasErrors(data)) {
		const errorDescription = (data[0].error?.data as JsonRpc2Response.Exception).description.default;
		logger.error(errorDescription);
		throw new Error(`Received error in Data Services response: ${errorDescription}`);
	}

	return data as JsonRpc2ResponseOK[];
}

async function sendRequest(request: RestRequestPayload): Promise<any> {
	const connector = ConnectorLocator.getInstance().getServerConnector() as RestServerConnector;
	logger.log(`Sending RPC request:`, request);
	const response = await connector.fetchData(request);
	if (!response.ok) {
		throw new Error(`Error fetching data with status code ${response.status}`);
	}
	return await response.json();
}

export function* dispatchJsonRpcRequest(jsonRpcRequest: JsonRpc2Request): SagaGenerator<JsonRpc2ResponseOK> {
	const response = yield* call(dispatchJsonRpcRequests, [jsonRpcRequest]);
	return response[0];
}
