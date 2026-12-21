/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.util

import com.mgmtp.a12.workflows.engine.internal.exceptions.ProcessVariableNotFoundException
import org.cibseven.bpm.engine.delegate.DelegateTask
import org.cibseven.bpm.engine.delegate.VariableScope

fun VariableScope.getVariableAsStringOrEmpty(variableName: String): String = (this.getVariable(variableName) ?: "") as String

fun VariableScope.getVariableAsStringOrThrow(
    variableName: String,
    exception: Exception = ProcessVariableNotFoundException("Variable with name $variableName not found"),
): String = getVariableOrThrow(variableName, exception)

fun VariableScope.geVariableAsStringOrNull(variableName: String): String? = (this.getVariable(variableName) ?: null) as String?

inline fun <reified T> VariableScope.getVariableOrThrow(
    variableName: String,
    exception: Exception = ProcessVariableNotFoundException("Variable with name $variableName not found"),
): T = (this.getVariable(variableName) ?: throw exception) as T

fun DelegateTask.setOutputVariable(variableName: String, value: String) = this.execution.setVariableLocal(variableName, value)
