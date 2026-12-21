/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.utils.service.rpc

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.TextNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.mgmtp.a12.dataservices.client.rpc.RequestBuilderFactory
import com.mgmtp.a12.dataservices.client.rpc.RpcOperationsClient
import com.mgmtp.a12.dataservices.rpc.JsonRpc2Response
import com.mgmtp.a12.dataservices.rpc.JsonRpc2ResponseError
import com.mgmtp.a12.workflows.shared.functions.testUtils.readResource
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.springframework.web.client.RestClientException
import org.springframework.web.server.ResponseStatusException

private class DataServicesRpcUtilTest {

    val rpcOperationsClient: RpcOperationsClient = mockk(relaxed = true)
    val objectMapper = jacksonObjectMapper()
    val dsRequestBuilderFactory: RequestBuilderFactory = RequestBuilderFactory(objectMapper)

    val jsonRpcRequestBuilder = JsonRpcRequestBuilder(
        rpcOperationsClient,
        dsRequestBuilderFactory,
    )

    companion object {
        const val DOCUMENT_MODEL_NAME = "SimplePerson_DM"
        const val ERROR_MESSAGE = "someErrorMessage"
        val document = readResource<JsonNode>(this::class, "/documents/someDocumentWithoutMetadata_SimplePerson_DM.json")
    }

    @Test
    fun `should successfully return rpc response when result is positive`() {
        // given
        val response = JsonRpc2Response(TextNode("somePositiveResult"))

        // when / then
        shouldNotThrowAny { trySingleRpcOrFail { response } }
    }

    @Test
    fun `should throw ResponseStatusException when response contains error`() {
        // given
        val error = JsonRpc2ResponseError(
            JsonRpc2ResponseError.INTERNAL_ERROR,
            ERROR_MESSAGE,
            objectMapper.nodeFactory.textNode("someErrorNode"),
        )
        val response = JsonRpc2Response(error)

        // when / then
        shouldThrow<ResponseStatusException> { trySingleRpcOrFail { response } }
    }

    @Test
    fun `should throw RestClientException when Data Services could not be reached`() {
        // given
        val request = jsonRpcRequestBuilder.buildAddDocumentRequest(
            DOCUMENT_MODEL_NAME,
            document,
        ).buildRequests()
        every { rpcOperationsClient.invoke(request) } throws RestClientException(ERROR_MESSAGE)

        // when / then
        shouldThrow<RestClientException> { trySingleRpcOrFail { rpcOperationsClient.invoke(request).single() } }
    }
}
