/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.templates

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.json.JSONArray
import org.json.JSONObject
import org.junit.jupiter.api.Test
import java.io.File

private class MessageEventTemplateTest {

    companion object {
        const val MESSAGE_EVENT_TEMPLATE_PATH = "src/main/resources/element-templates/message-event-template.json"
        const val TEMPLATE_ID = "messageThrowEventWithVariable"
        const val INTERMEDIATE_THROW_EVENT = "bpmn:IntermediateThrowEvent"
        const val END_EVENT = "bpmn:EndEvent"
    }

    private val templateVersions: List<JSONObject> =
        JSONArray(File(MESSAGE_EVENT_TEMPLATE_PATH).readText()).let { array ->
            (0 until array.length()).map { array.getJSONObject(it) }
        }

    private fun version(number: Int): JSONObject = templateVersions.single { it.getInt("version") == number }

    private fun JSONObject.appliesTo(): List<String> = getJSONArray("appliesTo").let { array ->
        (0 until array.length()).map { array.getString(it) }
    }

    @Test
    fun `should apply latest template version to intermediate throw events and end events`() {
        // when
        val latest = templateVersions.maxBy { it.getInt("version") }

        // then
        latest.getInt("version") shouldBe 2
        latest.getString("id") shouldBe TEMPLATE_ID
        latest.appliesTo() shouldContainExactly listOf(INTERMEDIATE_THROW_EVENT, END_EVENT)
    }

    @Test
    fun `should keep template bindings identical across versions`() {
        // given
        val v1 = version(1)
        val v2 = version(2)

        // then
        v1.getString("id") shouldBe TEMPLATE_ID
        v2.getString("id") shouldBe TEMPLATE_ID
        v1.appliesTo() shouldContainExactly listOf(INTERMEDIATE_THROW_EVENT)
        v2.getJSONArray("properties").similar(v1.getJSONArray("properties")) shouldBe true
    }
}
