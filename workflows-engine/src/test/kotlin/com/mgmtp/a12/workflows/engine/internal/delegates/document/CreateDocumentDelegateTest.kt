/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.document

import com.mgmtp.a12.workflows.engine.internal.util.ProcessEngineVariableNames
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.mockk.*
import org.cibseven.bpm.engine.delegate.DelegateExecution
import org.junit.jupiter.api.Test

private class CreateDocumentDelegateTest {

    val service: CreateDocumentService = mockk(relaxed = true)
    val delegate = CreateDocumentDelegate(service)
    val execution: DelegateExecution = mockk()
    val documentModelNameVar = CreateDocumentDelegateParameters.InputVars.DOCUMENT_MODEL_NAME.label
    val documentModelName = "Test_DM"

    @Test
    fun `should call service and set variable if doc model name is provided`() {
        // given
        every { execution.getVariable(documentModelNameVar) } returns documentModelName
        every { execution.setVariableLocal(any(), any()) } just runs

        // when/then
        shouldNotThrowAny { delegate.execute(execution) }
        verify(exactly = 1) { service.createDocument(documentModelName) }
        verify(exactly = 1) { execution.setVariableLocal(ProcessEngineVariableNames.NEW_DOC_REF_VARIABLE, any()) }
    }

    @Test
    fun `should throw exception if doc model name is missing`() {
        // given
        every { execution.getVariable(documentModelNameVar) } returns null

        // when/then
        shouldThrow<IllegalArgumentException> { delegate.execute(execution) }
    }
}
