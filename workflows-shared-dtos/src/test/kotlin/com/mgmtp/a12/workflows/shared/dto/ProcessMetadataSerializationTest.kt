/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.shared.dto

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.mgmtp.a12.workflows.shared.dtos.Process
import com.mgmtp.a12.workflows.shared.dtos.ProcessDefinition
import com.mgmtp.a12.workflows.shared.dtos.ProcessMetadata
import com.mgmtp.a12.workflows.shared.dtos.Task
import com.mgmtp.a12.workflows.shared.dtos.TaskDefinition
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test

private class ProcessMetadataSerializationTest {

    @Test
    fun `should serialize correctly when using object mapper with Kotlin module`() {
        // given
        val objectMapper = jacksonObjectMapper()
        val metadata = ProcessMetadata(
            ProcessDefinition("key", "name"),
            TaskDefinition("key", "name", "formKey"),
            Process("id", "bk", "initiator"),
            Task("id", "2022-02-11T09:20:00", "2022-02-11", "assignee"),
            "EMPTY",
        )

        // when
        val metadataString = objectMapper.writeValueAsString(metadata)
        println(metadataString)

        // then
        metadataString.shouldContain("ProcessDefinition")
        metadataString.shouldContain("TaskDefinition")
        metadataString.shouldContain("ID")
    }

    @Test
    fun `should deserialize successfully using object mapper with Kotlin module`() {
        // given
        val metadataString = this::class.java.getResource("/a12wf-metadata.json")!!.readText()
        val objectMapper = jacksonObjectMapper()

        // when
        val metadata = objectMapper.readValue(metadataString, ProcessMetadata::class.java)

        // then
        metadata.process.id shouldBe "530d14f2-107f-11ec-8308-803253632ada"
        metadata.task.creationDate shouldBe "2022-02-11T09:20:00"
    }
}
