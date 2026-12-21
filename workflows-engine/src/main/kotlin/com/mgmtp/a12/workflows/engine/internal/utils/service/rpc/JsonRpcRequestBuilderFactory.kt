/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.utils.service.rpc

import com.mgmtp.a12.dataservices.client.rpc.RequestBuilderFactory
import com.mgmtp.a12.dataservices.client.rpc.RpcOperationsClient
import org.springframework.stereotype.Component

@Component
class JsonRpcRequestBuilderFactory(
    private val rpcOperationsClient: RpcOperationsClient,
    private val requestBuilder: RequestBuilderFactory,
) {

    fun getJsonRpcRequestBuilder(): JsonRpcRequestBuilder = JsonRpcRequestBuilder(rpcOperationsClient, requestBuilder)
}
