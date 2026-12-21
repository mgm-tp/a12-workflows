/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.syncData

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.workflows.engine.internal.delegates.api.DelegateBeanNames.SYNC_AVAILABLE_FIELDS_DELEGATE
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.DelegateParameters
import com.mgmtp.a12.workflows.shared.dtos.FieldUpdatesDto
import com.mgmtp.a12.workflows.shared.logging.utils.logDelegateExecutionComplete
import com.mgmtp.a12.workflows.shared.logging.utils.logDelegateExecutionStart
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.cibseven.bpm.engine.delegate.DelegateExecution
import org.cibseven.bpm.engine.delegate.JavaDelegate
import org.springframework.stereotype.Component

/**
 * Service task delegate `${syncAvailableFieldsDelegate}`: refreshes process variables from
 * Data Services documents.
 *
 * For the documents in the required input `documentReferences` (a list or a comma-separated
 * string of document references), Data Services returns the field values that are mapped to
 * process variables; each one is set as a variable of the process instance, not only of the
 * current execution.
 */
@Component(SYNC_AVAILABLE_FIELDS_DELEGATE)
class SyncAvailableFieldsDelegate(private val service: SyncAvailableFieldsService) : JavaDelegate {

    override fun execute(execution: DelegateExecution) {
        logger().logDelegateExecutionStart()
        val documentReferences = execution.getListOrFail(
            SyncAvailableFieldsDelegateParameters.InputVars.DOCUMENT_REFERENCES.label,
        )
        val result = service.syncAvailableFields(documentReferences)

        val fieldUpdatesDto = jacksonObjectMapper().convertValue(result, FieldUpdatesDto::class.java)
        updateFieldsInProcess(execution, fieldUpdatesDto)
        logger().logDelegateExecutionComplete()
    }

    private fun updateFieldsInProcess(execution: DelegateExecution, fieldUpdatesDto: FieldUpdatesDto) {
        for (field in fieldUpdatesDto.modificationMap) {
            execution.processInstance.setVariable(field.key, field.value)
        }
    }

    /**
     * Reads [variableName] as a list of document references, given either as a list or as a
     * comma-separated string.
     *
     * @throws ClassCastException if the variable has any other type.
     */
    fun DelegateExecution.getListOrFail(variableName: String): List<DocumentReference> {
        val documentReferencesVariable = this.getVariable(variableName)
        val documentReferences = mutableListOf<DocumentReference>()

        when (documentReferencesVariable) {
            is String -> {
                for (docRef in documentReferencesVariable.toString().split(",").map { it.trim() }) {
                    documentReferences.add(DocumentReference(docRef))
                }
            }
            is List<*> -> {
                for (docRef in documentReferencesVariable as List<String>) {
                    documentReferences.add(DocumentReference(docRef))
                }
            }
            else -> {
                logger().error(
                    "$SYNC_AVAILABLE_FIELDS_DELEGATE was called with wrong assigment type for input parameter [documentReferences]. The assignment type has to be a List or comma separated String.",
                )
                throw ClassCastException()
            }
        }

        return documentReferences
    }
}

/** Inputs of [SyncAvailableFieldsDelegate]: required `documentReferences`; no output variable. */
class SyncAvailableFieldsDelegateParameters :
    DelegateParameters(
        mapOf(InputVars.DOCUMENT_REFERENCES.label to true),
    ) {
    enum class InputVars(val label: String) {
        DOCUMENT_REFERENCES("documentReferences"),
    }
}
