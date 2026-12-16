/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.operation

import com.googlecode.jsonrpc4j.JsonRpcParam
import com.mgmtp.a12.dataservices.common.anonymizing.Anonymizer
import com.mgmtp.a12.dataservices.rpc.RemoteOperation
import com.mgmtp.a12.uaa.authorization.DecisionContext
import com.mgmtp.a12.workflows.client.operation.WorkflowsOperationConstants.SEND_MESSAGE_OPERATION
import com.mgmtp.a12.workflows.client.operation.WorkflowsOperationConstants.WORKFLOWS_OPERATIONS_GROUP
import com.mgmtp.a12.workflows.engine.client.internal.ProcessEngineOperationBroker
import com.mgmtp.a12.workflows.extension.event.ProcessAfterMessageSendEvent
import com.mgmtp.a12.workflows.extension.event.ProcessBeforeMessageSendEvent
import com.mgmtp.a12.workflows.extension.internal.exception.WorkflowsRpcException
import com.mgmtp.a12.workflows.extension.internal.exception.WorkflowsRpcExceptionHandler
import com.mgmtp.a12.workflows.extension.internal.utils.convertJsonToProcessEngineMap
import com.mgmtp.a12.workflows.shared.dtos.MessageDto
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import jakarta.annotation.Nullable
import org.springframework.context.ApplicationEventPublisher
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.JsonNode

@Component
@RemoteOperation(name = SEND_MESSAGE_OPERATION, group = WORKFLOWS_OPERATIONS_GROUP)
class SendMessageOperation(
    private val anonymizer: Anonymizer,
    private val processEngineOperationBroker: ProcessEngineOperationBroker,
    private val eventPublisher: ApplicationEventPublisher,
    private val exceptionHandler: WorkflowsRpcExceptionHandler,
) {

    @PreAuthorize("hasUAAPermission('SendMessage')")
    @Transactional("dsTransactionManager")
    fun rpc(
        @DecisionContext("messageName") @JsonRpcParam("messageName") messageName: String,
        @DecisionContext("businessKey") @JsonRpcParam("businessKey") businessKey: String,
        @DecisionContext("processInstanceId") @Nullable @JsonRpcParam("processInstanceId") processInstanceId: String?,
        @DecisionContext("payload") @Nullable @JsonRpcParam("payload") payload: JsonNode?,
    ) {
        val anonProcessId = anonymizer.apply(processInstanceId)
        val anonMessageName = anonymizer.apply(messageName)
        val anonBusinessKey = anonymizer.apply(businessKey)
        logger().info(
            "{} is called with parameters [processInstanceId={}, messageName={}, businessKey={}].",
            SEND_MESSAGE_OPERATION,
            anonProcessId,
            anonMessageName,
            anonBusinessKey,
        )
        logger().debug(
            "{} is called with parameters [processInstanceId={}, messageName={}, businessKey={}].",
            SEND_MESSAGE_OPERATION,
            processInstanceId,
            messageName,
            businessKey,
        )
        try {
            val processEngineVariables = convertJsonToProcessEngineMap(payload)

            eventPublisher.publishEvent(
                ProcessBeforeMessageSendEvent(messageName, businessKey, processInstanceId, payload),
            )

            val messageBody = MessageDto(messageName, businessKey, processInstanceId, processEngineVariables)
            processEngineOperationBroker.sendMessage(messageBody)
            logger().debug("Message with name {} is sent", messageName)

            eventPublisher.publishEvent(
                ProcessAfterMessageSendEvent(messageName, businessKey, processInstanceId, payload),
            )
        } catch (iae: IllegalArgumentException) {
            logger().debug(iae.stackTraceToString())
            logger().debug("{} failed.", SEND_MESSAGE_OPERATION)
            throw iae
        } catch (e: Exception) {
            logger().debug(e.stackTraceToString())
            exceptionHandler.handleWorkflowsRpcException(WorkflowsRpcException(e, SEND_MESSAGE_OPERATION))
        }
        logger().debug("{} is completed.", SEND_MESSAGE_OPERATION)
    }
}
