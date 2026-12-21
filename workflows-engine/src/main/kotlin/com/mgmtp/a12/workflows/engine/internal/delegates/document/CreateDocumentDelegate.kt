/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.document

import com.mgmtp.a12.workflows.engine.internal.delegates.api.DelegateBeanNames.CREATE_DOCUMENT_DELEGATE
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.DelegateParameters
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.getDelegateStringInput
import com.mgmtp.a12.workflows.engine.internal.util.ProcessEngineVariableNames
import com.mgmtp.a12.workflows.shared.logging.utils.logDelegateExecutionComplete
import com.mgmtp.a12.workflows.shared.logging.utils.logDelegateExecutionStart
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.cibseven.bpm.engine.delegate.DelegateExecution
import org.cibseven.bpm.engine.delegate.JavaDelegate
import org.springframework.stereotype.Component

/**
 * Service task delegate `${createDocumentDelegate}`: creates an empty document of the
 * Document Model named by the required input `documentModelName` in Data Services.
 *
 * The reference of the new document is stored in the local variable `newDocRef` (see
 * [CreateDocumentDelegateParameters]); map it to a process variable with an output parameter to
 * use it in later steps.
 */
@Component(CREATE_DOCUMENT_DELEGATE)
class CreateDocumentDelegate(private val service: CreateDocumentService) : JavaDelegate {

    private val delegateName = this::class.simpleName!!
    private val delegateInputs = CreateDocumentDelegateParameters().inputs
    private val documentModelNameVar = CreateDocumentDelegateParameters.InputVars.DOCUMENT_MODEL_NAME.label
    private val docRefNameVar = CreateDocumentDelegateParameters.OutputVars.NEW_DOC_REF.label

    override fun execute(execution: DelegateExecution) {
        logger().logDelegateExecutionStart()
        val documentModelName = getDelegateStringInput(
            execution,
            delegateName,
            documentModelNameVar,
            delegateInputs[documentModelNameVar],
        )

        val createdDocRef = service.createDocument(documentModelName)
        execution.setVariableLocal(docRefNameVar, createdDocRef.toString())
        logger().debug("Successfully created document [docRef={}]", createdDocRef)
        logger().logDelegateExecutionComplete()
    }
}

/** Inputs and outputs of [CreateDocumentDelegate]: required `documentModelName`, output `newDocRef`. */
class CreateDocumentDelegateParameters :
    DelegateParameters(
        inputs = mapOf(InputVars.DOCUMENT_MODEL_NAME.label to true),
        outputs = listOf(OutputVars.NEW_DOC_REF.label),
    ) {
    enum class InputVars(val label: String) {
        DOCUMENT_MODEL_NAME("documentModelName"),
    }
    enum class OutputVars(val label: String) {
        NEW_DOC_REF(ProcessEngineVariableNames.NEW_DOC_REF_VARIABLE),
    }
}
