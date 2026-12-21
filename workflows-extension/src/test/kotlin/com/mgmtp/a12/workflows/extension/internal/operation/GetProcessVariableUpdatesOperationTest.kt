/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.operation

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.dataservices.document.persistence.internal.DefaultDocumentModelResolver
import com.mgmtp.a12.dataservices.rpc.RpcException
import com.mgmtp.a12.workflows.client.internal.operation.InternalOperationConstants.GET_PROCESS_VARIABLE_UPDATES_OPERATION
import com.mgmtp.a12.workflows.extension.internal.exception.WorkflowsRpcExceptionHandler
import com.mgmtp.a12.workflows.extension.internal.sync.WorkflowsDocumentModelWalker
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import com.mgmtp.a12.dataservices.document.DocumentService as DataServicesDocumentService

private class GetProcessVariableUpdatesOperationTest {

    val mockDocumentModelResolver: DefaultDocumentModelResolver = mockk(relaxed = true)
    val mockDocumentService: DataServicesDocumentService = mockk(relaxed = true)
    val workflowsDocumentModelWalker = WorkflowsDocumentModelWalker(mockDocumentModelResolver)

    // Subject under test
    val getProcessVariableUpdatesOperation = GetProcessVariableUpdatesOperation(
        mockDocumentModelResolver,
        mockDocumentService,
        workflowsDocumentModelWalker,
        WorkflowsRpcExceptionHandler(jacksonObjectMapper()),
    )

    @Test
    fun `should throw RpcException with correct payload if GET_PROCESS_VARIABLE_UPDATES_OPERATION fails`() {
        // given
        val someDocumentReferences = listOf(DocumentReference("SomeModel/1"))
        every { mockDocumentModelResolver.getDocumentModelById(any()) } throws Exception()

        // when/then
        val exception = shouldThrow<RpcException> {
            getProcessVariableUpdatesOperation.rpc(someDocumentReferences)
        }

        // then
        exception.operationError.operationId shouldBe GET_PROCESS_VARIABLE_UPDATES_OPERATION
        exception.message?.lowercase() shouldContain "could not get annotated fields"
    }
}
