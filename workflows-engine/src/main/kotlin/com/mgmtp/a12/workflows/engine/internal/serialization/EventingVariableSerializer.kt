/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.serialization

import com.fasterxml.jackson.databind.ObjectMapper
import org.cibseven.bpm.engine.impl.variable.serializer.JavaObjectSerializer
import org.springframework.context.ApplicationEventPublisher
import java.io.IOException

data class ProcessVariableBeforeSerializationEvent(var variable: String)
data class ProcessVariableBeforeDeserializationEvent(var variable: String)

class EventingVariableSerializer(
    private val eventPublisher: ApplicationEventPublisher,
    private val objectMapper: ObjectMapper,
) : JavaObjectSerializer() {

    override fun serializeToByteArray(deserializedObject: Any?): ByteArray {
        val event = ProcessVariableBeforeSerializationEvent(objectMapper.writeValueAsString(deserializedObject))
        eventPublisher.publishEvent(event)

        return super.serializeToByteArray(event.variable)
    }

    override fun deserializeFromByteArray(bytes: ByteArray?, objectTypeName: String?): Any {
        val variable = super.deserializeFromByteArray(bytes, objectTypeName)
        val event = ProcessVariableBeforeDeserializationEvent(variable as String)
        eventPublisher.publishEvent(event)

        try {
            return objectMapper.readValue(event.variable, Class.forName(objectTypeName))
        } catch (e: IOException) {
            throw IOException("Error during variable deserialization: ${e.message}")
        }
    }
}
