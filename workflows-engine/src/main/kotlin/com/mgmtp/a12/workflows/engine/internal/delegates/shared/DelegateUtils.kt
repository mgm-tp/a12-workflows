/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.shared

import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.dataservices.relationship.spec.RelationshipRoleSpec
import com.mgmtp.a12.workflows.engine.internal.util.getVariableAsStringOrEmpty
import com.mgmtp.a12.workflows.engine.internal.util.getVariableAsStringOrThrow
import org.cibseven.bpm.engine.delegate.DelegateExecution

/**
 * Reads the process variable [variableName] as a string.
 *
 * @throws IllegalArgumentException naming [delegateName] if the variable is missing.
 */
fun DelegateExecution.getOrFail(variableName: String, delegateName: String) = getVariableAsStringOrThrow(
    variableName,
    IllegalArgumentException("Error trying to read required inputs for $delegateName."),
)

/**
 * Reads the delegate input [inputParameterName] as a string: a required input
 * ([inputParameterRequired] `true`) fails like [getOrFail] when missing, an optional one
 * yields an empty string.
 */
fun getDelegateStringInput(
    execution: DelegateExecution,
    delegateName: String,
    inputParameterName: String,
    inputParameterRequired: Boolean?,
): String = if (inputParameterRequired == true) {
    execution.getOrFail(inputParameterName, delegateName)
} else {
    execution.getVariableAsStringOrEmpty(inputParameterName)
}

/** Creates the role spec that binds the document [docRef] to [role] in a relationship link. */
fun createRelationshipRoleSpec(docRef: String, role: String) = RelationshipRoleSpec(role, DocumentReference(docRef))

/**
 * Input/output contract of a Workflows delegate as seen from the BPMN model.
 *
 * @property inputs input variable names mapped to whether the input is required.
 * @property outputs names of the local variables the delegate sets on its execution.
 */
open class DelegateParameters(val inputs: Map<String, Boolean>, val outputs: List<String> = emptyList())
