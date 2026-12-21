/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.testUtils

import com.fasterxml.jackson.databind.ObjectMapper
import com.mgmtp.a12.dataservices.model.GenericModel
import com.mgmtp.a12.dataservices.model.GenericModelContent
import com.mgmtp.a12.model.header.DefaultHeaderParser

fun buildGenericModel(modelString: String): GenericModel {
    val headerParser = DefaultHeaderParser()
    val header = headerParser.parseJson(modelString)

    val objectMapper = ObjectMapper()
    val model = objectMapper.readTree(modelString)
    val modelContent = model.findValue("content")

    return GenericModel(header, GenericModelContent(objectMapper.writeValueAsString(modelContent)))
}
