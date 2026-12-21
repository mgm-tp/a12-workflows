/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.operation

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.mgmtp.a12.dataservices.document.DocumentService
import com.mgmtp.a12.dataservices.document.support.DocumentSupport
import com.mgmtp.a12.dataservices.rpc.RpcException
import com.mgmtp.a12.workflows.client.internal.operation.InternalOperationConstants.CREATE_DOCUMENT_OPERATION
import com.mgmtp.a12.workflows.extension.internal.exception.WorkflowsRpcExceptionHandler
import com.mgmtp.a12.workflows.extension.testFixtures.TestResources.Names.DOCUMENT_MODEL_NAME_WITH_METADATA
import com.mgmtp.a12.workflows.shared.functions.testUtils.readResource
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import org.junit.jupiter.api.Test

private class CreateDocumentOperationTest {

    val mockDocumentSupport: DocumentSupport = mockk(relaxed = true)
    val mockDocumentService: DocumentService = mockk(relaxed = true)
    val spyObjectMapper: ObjectMapper = spyk(jacksonObjectMapper())

    // Subject under test
    val createDocumentOperation = CreateDocumentOperation(
        mockDocumentSupport,
        mockDocumentService,
        spyObjectMapper,
        WorkflowsRpcExceptionHandler(spyObjectMapper),
    )

    companion object {
        val documentWithMetadataNode = readResource<JsonNode>(this::class, "/documents/validDocument.json")
    }

    @Test
    fun `should throw RpcException with correct payload if CREATE_DOCUMENT_OPERATION fails`() {
        // given
        every { mockDocumentSupport.convertJSONToDocument(any(), any()) } throws Exception()

        // when/then
        val exception = shouldThrow<RpcException> {
            createDocumentOperation.rpc(DOCUMENT_MODEL_NAME_WITH_METADATA, documentWithMetadataNode)
        }

        // then
        exception.operationError.operationId shouldBe CREATE_DOCUMENT_OPERATION
        exception.message?.lowercase() shouldContain "could not create document"
    }
}
