/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.operation.outbox.postprocessors

import com.mgmtp.a12.workflows.consumer.internal.commands.OutboxCommand
import com.mgmtp.a12.workflows.extension.internal.operation.outbox.JmsConstants.JMS_GROUP_HEADER
import com.mgmtp.a12.workflows.extension.internal.operation.outbox.JmsConstants.TIMESTAMP_HEADER
import com.mgmtp.a12.workflows.extension.internal.utils.getNanosSinceEpoch
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import jakarta.jms.Message
import org.springframework.jms.core.MessagePostProcessor

@Deprecated("Asynchronous mode is deprecated and will be removed in 2026.06.")
class OrderingByBusinessKeyPostProcessor : MessagePostProcessor {

    override fun postProcessMessage(message: Message): Message {
        val command = message.getBody(OutboxCommand::class.java)

        logger().debug("Started post processing outbox command {}", command)

        // Setting properties is required to assign command for a specific process / business key to the same JMS
        // message group, which guarantees ordering and load balancing: https://activemq.apache.org/message-groups.html
        message.setStringProperty(JMS_GROUP_HEADER, command.businessKey)
        message.setLongProperty(TIMESTAMP_HEADER, getNanosSinceEpoch())

        logger().debug("Successfully finished post processing outbox command {}", command)

        return message
    }
}
