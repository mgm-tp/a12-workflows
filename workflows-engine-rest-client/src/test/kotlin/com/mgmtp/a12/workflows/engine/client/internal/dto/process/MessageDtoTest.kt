/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.client.internal.dto.process

import com.fasterxml.jackson.module.kotlin.convertValue
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.mgmtp.a12.workflows.shared.dtos.MessageDto
import com.mgmtp.a12.workflows.shared.dtos.ProcessEngineVariable
import com.mgmtp.a12.workflows.shared.functions.testUtils.readResource
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

private class MessageDtoTest {

    val jacksonObjectMapper = jacksonObjectMapper()

    companion object {
        const val MESSAGE_NAME = "someMessageName"
        const val BUSINESS_KEY = "someBusinessKey"
        const val PROCESS_INSTANCE_ID = "someProcessInstanceId"
        const val PROCESS_VARIABLE_NAME = "additionalVariable"
        const val PROCESS_VARIABLE_VALUE = "test"

        val messageDtoString =
            readResource<String>(this::class, "/dto/messageDto.json")
    }

    @Test
    fun `should successfully convert string to MessageDto`() {
        // when
        val messageDto = jacksonObjectMapper.readValue<MessageDto>(messageDtoString)

        // then
        messageDto.messageName shouldBe MESSAGE_NAME
        messageDto.businessKey shouldBe BUSINESS_KEY
        messageDto.processInstanceId shouldBe PROCESS_INSTANCE_ID

        val processVariablesAsMap = jacksonObjectMapper.convertValue<Map<String, ProcessEngineVariable<*>>>(messageDto.processVariables)
        processVariablesAsMap.size shouldBe 1
        processVariablesAsMap[PROCESS_VARIABLE_NAME]?.value shouldBe PROCESS_VARIABLE_VALUE
    }
}
