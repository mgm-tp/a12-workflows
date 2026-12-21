/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.setstatus

import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.workflows.engine.internal.delegates.api.DelegateBeanNames.SET_STATUS_DELEGATE
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.DelegateParameters
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.getDelegateStringInput
import com.mgmtp.a12.workflows.shared.logging.utils.logDelegateExecutionStart
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.cibseven.bpm.engine.delegate.DelegateExecution
import org.cibseven.bpm.engine.delegate.JavaDelegate
import org.springframework.stereotype.Component

/**
 * Service task delegate `${setStatusDelegate}`: sets one field of a Data Services document,
 * typically its status field, to a new value.
 *
 * Inputs are described by [SetStatusDelegateParameters]. `pathToField` is the field path in the
 * document (e.g. `/root/group/status`); `repetitions` selects the repetition index per path segment
 * as a comma-separated list (e.g. `1,2,1`) and must have one entry per segment. Without
 * `repetitions`, the first repetition (index `1`) is used for every segment.
 *
 * @throws IllegalArgumentException if a required input is missing or the number of
 *   repetitions does not match the number of path segments.
 */
@Component(SET_STATUS_DELEGATE)
class SetStatusDelegate(private val service: SetStatusService) : JavaDelegate {

    private val delegateName = this::class.simpleName!!
    private val delegateInputs = SetStatusDelegateParameters().inputs
    private val docRefVar = SetStatusDelegateParameters.InputVars.DOCUMENT_REFERENCE.label
    private val newValueVar = SetStatusDelegateParameters.InputVars.NEW_VALUE.label
    private val pathToFieldVar = SetStatusDelegateParameters.InputVars.PATH_TO_FIELD.label
    private val repetitionsVar = SetStatusDelegateParameters.InputVars.REPETITIONS.label

    override fun execute(execution: DelegateExecution) {
        val documentReference = getDelegateStringInput(
            execution,
            delegateName,
            docRefVar,
            delegateInputs[docRefVar],
        )
        val pathToField = getDelegateStringInput(
            execution,
            delegateName,
            pathToFieldVar,
            delegateInputs[pathToFieldVar],
        )
        val repetitions = getDelegateStringInput(
            execution,
            delegateName,
            repetitionsVar,
            delegateInputs[repetitionsVar],
        )
        val newValue = getDelegateStringInput(
            execution,
            delegateName,
            newValueVar,
            delegateInputs[newValueVar],
        )

        val repetitionsArray: IntArray = when {
            repetitions.isEmpty() -> generateDefaultRepetitions(pathToField)
            else -> validateAndParseRepetitions(repetitions, pathToField)
        }
        logger().logDelegateExecutionStart(
            variables = mapOf(
                "docRef" to documentReference,
                "pathToField" to pathToField,
                "repetitions" to repetitions,
            ),
        )

        service.setStatus(DocumentReference(documentReference), pathToField, repetitionsArray, newValue)
    }

    /*
     * Default repetitions simply set index 1 for all path parts, e.g. for path /a/b/c/d would be [1,1,1,1].
     */
    private fun generateDefaultRepetitions(pathToField: String): IntArray {
        val numberOfPathParts = pathToField.count { it == '/' }
        return IntArray(numberOfPathParts) { 1 }
    }

    /**
     * Parses the comma-separated [repetitions] into repetition indexes for [pathToField].
     *
     * @throws IllegalArgumentException if the number of indexes differs from the number of path segments.
     */
    fun validateAndParseRepetitions(repetitions: String, pathToField: String): IntArray {
        val numberOfPathParts = pathToField.count { it == '/' }
        val numberOfRepetitionParts = repetitions.count { it == ',' } + 1

        if (numberOfRepetitionParts != numberOfPathParts) {
            throw IllegalArgumentException("Number of repetition values does not match number of path parts")
        }

        return repetitions.split(",")
            .map { it.trim().toInt() }
            .toIntArray()
    }
}

/**
 * Inputs of [SetStatusDelegate]: `documentReference`, `newValue` and `pathToField` are required,
 * `repetitions` is optional. The delegate has no output variable.
 */
class SetStatusDelegateParameters :
    DelegateParameters(
        mapOf(
            InputVars.DOCUMENT_REFERENCE.label to true,
            InputVars.NEW_VALUE.label to true,
            InputVars.PATH_TO_FIELD.label to true,
            InputVars.REPETITIONS.label to false,
        ),
    ) {
    enum class InputVars(val label: String) {
        DOCUMENT_REFERENCE("documentReference"),
        NEW_VALUE("newValue"),
        PATH_TO_FIELD("pathToField"),
        REPETITIONS("repetitions"),
    }
}
