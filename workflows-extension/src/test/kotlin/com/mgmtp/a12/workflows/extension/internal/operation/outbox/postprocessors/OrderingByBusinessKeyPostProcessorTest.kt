/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.operation.outbox.postprocessors

import com.mgmtp.a12.workflows.consumer.internal.commands.AssignTaskOutboxCommand
import com.mgmtp.a12.workflows.consumer.internal.commands.CompleteTaskOutboxCommand
import com.mgmtp.a12.workflows.consumer.internal.commands.OutboxCommand
import com.mgmtp.a12.workflows.consumer.internal.commands.SendMessageOutboxCommand
import com.mgmtp.a12.workflows.consumer.internal.commands.StartProcessOutboxCommand
import com.mgmtp.a12.workflows.extension.internal.operation.outbox.JmsConstants
import com.mgmtp.a12.workflows.shared.dtos.MessageDto
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import jakarta.jms.Message
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

private class OrderingByBusinessKeyPostProcessorTest {

    val mockMessage: Message = mockk(relaxed = true)

    // Subject under test
    val postProcessor = OrderingByBusinessKeyPostProcessor()

    companion object {

        @JvmStatic
        fun outboxCommandProvider() = setOf(
            StartProcessOutboxCommand("someProcessDefinition", "someBusinessKey", emptyMap()),
            AssignTaskOutboxCommand("someTaskId", "someBusinessKey", "someAssignee"),
            CompleteTaskOutboxCommand("someTaskId", "someBusinessKey"),
            SendMessageOutboxCommand(MessageDto("someMessageName", "someBusinessKey", "someProcessInstanceId")),
        )
    }

    @ParameterizedTest
    @MethodSource("outboxCommandProvider")
    fun `should set correct message group header`(outboxCommand: OutboxCommand) {
        // given
        every { mockMessage.getBody(OutboxCommand::class.java) } returns outboxCommand

        // when
        postProcessor.postProcessMessage(mockMessage)

        // then
        verify(exactly = 1) { mockMessage.setStringProperty(JmsConstants.JMS_GROUP_HEADER, outboxCommand.businessKey) }
    }

    @ParameterizedTest
    @MethodSource("outboxCommandProvider")
    fun `should set timestamp header`(outboxCommand: OutboxCommand) {
        // given
        every { mockMessage.getBody(OutboxCommand::class.java) } returns outboxCommand

        // when
        postProcessor.postProcessMessage(mockMessage)

        // then
        verify(exactly = 1) { mockMessage.setLongProperty(JmsConstants.TIMESTAMP_HEADER, any()) }
    }
}
