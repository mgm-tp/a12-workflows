/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.serialization

import com.fasterxml.jackson.databind.ObjectMapper
import org.cibseven.bpm.engine.impl.cfg.AbstractProcessEnginePlugin
import org.cibseven.bpm.engine.impl.cfg.ProcessEngineConfigurationImpl
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.annotation.Configuration

@Configuration
@ConditionalOnProperty(name = ["mgmtp.a12.workflows.engine.variables.encryption.enabled"], havingValue = "true")
class EventingVariableSerializationPlugin(
    private val eventPublisher: ApplicationEventPublisher,
    private val objectMapper: ObjectMapper,
) : AbstractProcessEnginePlugin() {

    override fun preInit(processEngineConfiguration: ProcessEngineConfigurationImpl) {
        val eventingVariableSerializer = EventingVariableSerializer(eventPublisher, objectMapper)

        processEngineConfiguration.customPreVariableSerializers.add(eventingVariableSerializer)
        processEngineConfiguration.customPostVariableSerializers.add(eventingVariableSerializer)
    }
}
