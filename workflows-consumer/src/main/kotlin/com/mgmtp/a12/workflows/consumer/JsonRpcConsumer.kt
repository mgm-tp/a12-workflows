/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.consumer

import com.mgmtp.a12.workflows.consumer.internal.commands.*
import com.mgmtp.a12.workflows.engine.client.internal.ProcessEngineClient
import com.mgmtp.a12.workflows.shared.internal.constants.OutboxConstants.WORKFLOWS_OUTBOX_QUEUE
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.springframework.jms.annotation.JmsListener

@Deprecated("Asynchronous mode is deprecated and will be removed in 2026.06.")
class JsonRpcConsumer(
    private val processEngineClient: ProcessEngineClient,
) {
    @JmsListener(destination = WORKFLOWS_OUTBOX_QUEUE)
    fun consume(outboxCommand: OutboxCommand) {
        when (outboxCommand) {
            is AssignTaskOutboxCommand -> consumeAssignTaskOutboxCommand(outboxCommand)
            is CompleteTaskOutboxCommand -> consumeCompleteTaskOutboxCommand(outboxCommand)
            is SendMessageOutboxCommand -> consumeSendMessageOutboxCommand(outboxCommand)
            is StartProcessOutboxCommand -> consumeStartProcessOutboxCommand(outboxCommand)
        }
    }

    private fun consumeAssignTaskOutboxCommand(assignTaskCommand: AssignTaskOutboxCommand) {
        logger().debug(
            "Starting to consume outbox command of type {}: {}",
            AssignTaskOutboxCommand::class.simpleName,
            assignTaskCommand,
        )

        val (taskId, businessKey, assignee) = assignTaskCommand
        processEngineClient.assign(taskId, businessKey, assignee)

        logger().debug(
            "Successfully assigned task [{}] to [{}] based on outbox command: {}",
            taskId,
            assignee,
            assignTaskCommand,
        )
    }

    private fun consumeCompleteTaskOutboxCommand(completeTaskCommand: CompleteTaskOutboxCommand) {
        logger().debug(
            "Starting to consume outbox command of type {}: {}",
            CompleteTaskOutboxCommand::class.simpleName,
            completeTaskCommand,
        )

        val (taskId, businessKey) = completeTaskCommand
        processEngineClient.completeTask(taskId, businessKey)

        logger().debug("Successfully completed task [{}] based on outbox command: {}", taskId, completeTaskCommand)
    }

    private fun consumeSendMessageOutboxCommand(sendMessageCommand: SendMessageOutboxCommand) {
        logger().debug(
            "Starting to consume outbox command of type {}: {}",
            SendMessageOutboxCommand::class.simpleName,
            sendMessageCommand,
        )

        processEngineClient.sendMessage(sendMessageCommand.message)

        val (_, businessKey, processInstanceId) = sendMessageCommand.message
        logger().debug(
            "Successfully sent message for businessKey [{}] and processInstanceId [{}] based on outbox command: {}",
            businessKey,
            processInstanceId,
            sendMessageCommand,
        )
    }

    private fun consumeStartProcessOutboxCommand(startProcessOutboxCommand: StartProcessOutboxCommand) {
        logger().debug(
            "Starting to consume outbox command of type: {}: {}",
            StartProcessOutboxCommand::class.simpleName,
            startProcessOutboxCommand,
        )

        logger().info("Requesting process engine to start instance of ${startProcessOutboxCommand.processDefinition}")
        val (processDefinition, businessKey, variables) = startProcessOutboxCommand
        processEngineClient.startProcessInstance(
            processDefinition,
            businessKey,
            variables,
        )
        logger().info("Successfully started instance of ${startProcessOutboxCommand.processDefinition}")
    }
}
