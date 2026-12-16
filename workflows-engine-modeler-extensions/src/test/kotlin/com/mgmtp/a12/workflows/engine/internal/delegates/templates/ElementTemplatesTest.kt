/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.templates

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.json.JSONArray
import org.json.JSONObject
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import java.io.File
import java.util.stream.Stream

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
private class ElementTemplatesTest {

    companion object {
        const val ELEMENT_TEMPLATE_DIRECTORY_PATH = "src/main/resources/element-templates"
        const val ELEMENT_TEMPLATE_ID = "id"
    }

    @ParameterizedTest
    @MethodSource("getElementTemplates")
    fun `should verify all element template versions share the same template id`(parsedElementTemplate: JSONArray) {
        var elementTemplateId = ""
        parsedElementTemplate.forEach { elementTemplateVersion ->
            val currentElementTemplateVersionId = (elementTemplateVersion as JSONObject).getString(ELEMENT_TEMPLATE_ID)
            if (elementTemplateId == "") {
                elementTemplateId = currentElementTemplateVersionId
            } else {
                elementTemplateId shouldBe currentElementTemplateVersionId
            }
        }
        elementTemplateId shouldNotBe ""
    }

    fun getElementTemplates(): Stream<JSONArray> {
        var parsedElementTemplates: Stream<JSONArray> = Stream.empty()
        val elementTemplateDirectory = File(ELEMENT_TEMPLATE_DIRECTORY_PATH)
        elementTemplateDirectory.listFiles()!!.forEach { file ->
            val elementTemplateContent = file.bufferedReader().use { it.readText() }
            val elementTemplateJsonArray = JSONArray(elementTemplateContent)
            parsedElementTemplates = Stream.concat(parsedElementTemplates, Stream.of(elementTemplateJsonArray))
        }
        return parsedElementTemplates
    }
}
