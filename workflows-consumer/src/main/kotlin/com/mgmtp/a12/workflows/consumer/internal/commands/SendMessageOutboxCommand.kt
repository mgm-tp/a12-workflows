/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.consumer.internal.commands

import com.mgmtp.a12.workflows.shared.dtos.MessageDto
import java.io.Serializable

data class SendMessageOutboxCommand(
    val message: MessageDto,
) : OutboxCommand,
    Serializable {
    override val businessKey: String
        get() = message.businessKey
}
