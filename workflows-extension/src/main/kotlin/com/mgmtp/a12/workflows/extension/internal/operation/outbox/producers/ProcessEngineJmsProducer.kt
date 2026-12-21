/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.operation.outbox.producers

import com.mgmtp.a12.workflows.consumer.internal.commands.AssignTaskOutboxCommand
import com.mgmtp.a12.workflows.consumer.internal.commands.CompleteTaskOutboxCommand
import com.mgmtp.a12.workflows.consumer.internal.commands.SendMessageOutboxCommand
import com.mgmtp.a12.workflows.consumer.internal.commands.StartProcessOutboxCommand
import com.mgmtp.a12.workflows.engine.client.internal.ProcessEngineOperationBroker
import com.mgmtp.a12.workflows.extension.internal.operation.outbox.postprocessors.OrderingByBusinessKeyPostProcessor
import com.mgmtp.a12.workflows.shared.dtos.MessageDto
import com.mgmtp.a12.workflows.shared.dtos.ProcessEngineVariable
import com.mgmtp.a12.workflows.shared.internal.constants.OutboxConstants.WORKFLOWS_OUTBOX_QUEUE
import org.springframework.jms.core.JmsTemplate

/**
 * Outbox producer using JmsTemplate to send messages to outbox.
 *
 * @deprecated Asynchronous mode is deprecated and will be removed in 2026.06.
 */
@Deprecated("Asynchronous mode is deprecated and will be removed in 2026.06.")
class ProcessEngineJmsProducer(
    private val jmsTemplate: JmsTemplate,
    private val orderingByBusinessKeyPostProcessor: OrderingByBusinessKeyPostProcessor,
) : ProcessEngineOperationBroker {

    override fun startProcessInstance(
        processDefinitionKey: String,
        businessKey: String,
        variables: Map<String, ProcessEngineVariable<*>>,
    ) {
        val outboxCommand = StartProcessOutboxCommand(processDefinitionKey, businessKey, variables)
        jmsTemplate.convertAndSend(WORKFLOWS_OUTBOX_QUEUE, outboxCommand, orderingByBusinessKeyPostProcessor)
    }

    override fun completeTask(taskId: String, businessKey: String, variables: Map<String, ProcessEngineVariable<*>>) {
        val outboxCommand = CompleteTaskOutboxCommand(taskId, businessKey)
        jmsTemplate.convertAndSend(WORKFLOWS_OUTBOX_QUEUE, outboxCommand, orderingByBusinessKeyPostProcessor)
    }

    override fun assign(taskId: String, businessKey: String, assignee: String) {
        val outboxCommand = AssignTaskOutboxCommand(taskId, businessKey, assignee)
        jmsTemplate.convertAndSend(WORKFLOWS_OUTBOX_QUEUE, outboxCommand, orderingByBusinessKeyPostProcessor)
    }

    override fun sendMessage(message: MessageDto) {
        val outboxCommand = SendMessageOutboxCommand(message)
        jmsTemplate.convertAndSend(WORKFLOWS_OUTBOX_QUEUE, outboxCommand, orderingByBusinessKeyPostProcessor)
    }
}
