/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.utils

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.mgmtp.a12.workflows.shared.dtos.ProcessEngineVariable

fun convertJsonToProcessEngineMap(variables: JsonNode?): Map<String, ProcessEngineVariable<*>> {
    val vars = jacksonObjectMapper().convertValue(variables, object : TypeReference<Map<String, Any>?>() {})
    return vars?.mapValues { ProcessEngineVariable(it.value) } ?: emptyMap()
}
