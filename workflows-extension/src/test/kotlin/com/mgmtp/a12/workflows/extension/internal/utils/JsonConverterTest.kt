/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.utils

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.google.gson.Gson
import com.mgmtp.a12.workflows.shared.dtos.ProcessEngineVariable
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.jupiter.api.Test

private class JsonConverterTest {

    val input = """
            {
              "a": "value/1",
              "b": ["value/2","value/3"]
            }
    """.trimIndent()

    @Test
    fun `should convert json node with different variable types to Process Engine map`() {
        val jsonNode = jacksonObjectMapper().readTree(input)
        val result = convertJsonToProcessEngineMap(jsonNode)

        result.shouldNotBeNull()
        result.size shouldBe 2

        result["a"].shouldBeInstanceOf<ProcessEngineVariable<String>>()
        result["b"].shouldBeInstanceOf<ProcessEngineVariable<String>>()

        result["a"]?.value.toString() shouldBe "value/1"
        result["b"]?.value shouldBe arrayListOf("value/2", "value/3")
    }

    @Test
    fun `should convert tested json node to Process Engine map`() {
        val someComplexVariable = """
            {
                "someComplexVariable": $input
            }
        """.trimIndent()

        val jsonNode = jacksonObjectMapper().readTree(someComplexVariable)
        val result = convertJsonToProcessEngineMap(jsonNode)

        result.shouldNotBeNull()

        result["someComplexVariable"].shouldBeInstanceOf<ProcessEngineVariable<Map<String, Any>>>()
        result["someComplexVariable"]?.value shouldBe Gson().fromJson(input, HashMap::class.java)
    }

    @Test
    fun `should return empty map if json node has empty string as value`() {
        val input = ""
        val jsonNode = jacksonObjectMapper().readTree(input)
        val result = convertJsonToProcessEngineMap(jsonNode)

        result.shouldBeEmpty()
    }

    @Test
    fun `should return empty map if json node is null`() {
        val result = convertJsonToProcessEngineMap(null)

        result.shouldBeEmpty()
    }
}
