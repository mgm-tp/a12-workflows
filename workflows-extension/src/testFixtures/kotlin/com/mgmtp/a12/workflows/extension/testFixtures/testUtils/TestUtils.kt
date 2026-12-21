/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.testFixtures.testUtils

import org.springframework.expression.EvaluationContext
import org.springframework.expression.spel.support.StandardEvaluationContext
import java.lang.reflect.Field

fun getEvaluationContextVariables(evaluationContext: EvaluationContext?): Map<String, Any> {
    val field: Field = StandardEvaluationContext::class.java.getDeclaredField("variables")
    field.isAccessible = true // Make the private field accessible

    return field.get(evaluationContext) as Map<String, Any>
}
