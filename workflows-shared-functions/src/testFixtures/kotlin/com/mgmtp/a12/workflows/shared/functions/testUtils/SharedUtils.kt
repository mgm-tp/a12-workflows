/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.shared.functions.testUtils

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import kotlin.reflect.KClass

inline fun <reified T> readResource(clazz: KClass<*>, resourcePath: String): T = when (T::class) {
    String::class -> clazz.java.getResource(resourcePath)!!.readText() as T
    else -> jacksonObjectMapper().readValue(clazz.java.getResource(resourcePath)!!.readText())
}
