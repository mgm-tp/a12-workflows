/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.operation

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.mgmtp.a12.dataservices.document.DataServicesDocument
import com.mgmtp.a12.dataservices.document.DataServicesDocumentFactory
import com.mgmtp.a12.dataservices.document.DocumentPart
import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.dataservices.document.DocumentService
import com.mgmtp.a12.dataservices.document.persistence.DocumentComputationStrategy
import com.mgmtp.a12.dataservices.document.persistence.DocumentValidationStrategy
import com.mgmtp.a12.dataservices.document.persistence.IDocumentRepository
import com.mgmtp.a12.dataservices.rpc.RpcException
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2
import com.mgmtp.a12.workflows.client.internal.operation.InternalOperationConstants
import com.mgmtp.a12.workflows.extension.internal.exception.WorkflowsRpcExceptionHandler
import com.mgmtp.a12.workflows.extension.internal.operation.workarounds.WorkaroundToCreateDocumentMetadata
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import java.util.*

private class SetStatusOperationTest {

    val mockDocumentRepository: IDocumentRepository = mockk(relaxed = true)
    val mockWorkaroundToCreateDocumentMetadata: WorkaroundToCreateDocumentMetadata = mockk(relaxed = true)
    val mockDataDocumentServiceFactory: DataServicesDocumentFactory = mockk(relaxed = true)
    val mockDocumentService: DocumentService = mockk(relaxed = true)
    val mockDataServicesDocument: DataServicesDocument = mockk(relaxed = true)
    val documentPart = DocumentPart("/root/status", "REVIEWED", intArrayOf(1, 1))

    val setStatusOperation = SetStatusOperation(
        mockDocumentRepository,
        mockWorkaroundToCreateDocumentMetadata,
        mockDataDocumentServiceFactory,
        mockDocumentService,
        WorkflowsRpcExceptionHandler(jacksonObjectMapper()),
    )

    companion object {
        const val DOCUMENT_MODEL_NAME = "TestForValidation_DM"
        val docRef = DocumentReference(DOCUMENT_MODEL_NAME, "1")
    }

    @Test
    fun `should throw RpcException with correct payload if UPDATE_DOCUMENT_OPERATION fails`() {
        // given
        every { mockDocumentRepository.findByDocumentReference(docRef) } returns null

        // when/then
        val exception = shouldThrow<RpcException> {
            setStatusOperation.rpc(docRef, documentPart)
        }

        // then
        exception.operationError.operationId shouldBe InternalOperationConstants.SET_STATUS_OPERATION
        exception.message?.lowercase() shouldContain "could not update document"
    }

    @Test
    fun `should call document service without validation`() {
        // given
        every { mockDataServicesDocument.metadata.docRef } returns docRef
        every { mockDocumentRepository.findByDocumentReference(docRef) } returns Optional.of(mockDataServicesDocument)

        // when
        setStatusOperation.rpc(docRef, documentPart)

        // then
        verify(exactly = 1) {
            mockDocumentService.update(
                docRef,
                any<DocumentV2>(),
                null,
                DocumentValidationStrategy.NO_VALIDATION,
                DocumentComputationStrategy.DEFAULT_CONFIGURATION,
            )
        }
    }
}
