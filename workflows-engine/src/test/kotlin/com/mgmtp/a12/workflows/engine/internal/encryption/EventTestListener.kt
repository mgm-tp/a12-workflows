/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.encryption

import com.mgmtp.a12.workflows.engine.internal.serialization.ProcessVariableBeforeDeserializationEvent
import com.mgmtp.a12.workflows.engine.internal.serialization.ProcessVariableBeforeSerializationEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import java.util.*

@Component
class EventTestListener {

    @EventListener
    fun handleEncryption(event: ProcessVariableBeforeSerializationEvent) {
        event.variable = Base64.getEncoder().encodeToString(event.variable.toByteArray())
    }

    @EventListener
    fun handleDecryption(event: ProcessVariableBeforeDeserializationEvent) {
        event.variable = String(Base64.getDecoder().decode(event.variable))
    }
}
