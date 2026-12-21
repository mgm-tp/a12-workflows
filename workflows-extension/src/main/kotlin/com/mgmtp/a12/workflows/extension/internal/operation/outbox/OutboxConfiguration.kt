/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.operation.outbox

import com.mgmtp.a12.workflows.consumer.JsonRpcConsumer
import com.mgmtp.a12.workflows.engine.client.internal.ProcessEngineClient
import com.mgmtp.a12.workflows.engine.client.internal.ProcessEngineOperationBroker
import com.mgmtp.a12.workflows.extension.internal.operation.outbox.postprocessors.OrderingByBusinessKeyPostProcessor
import com.mgmtp.a12.workflows.extension.internal.operation.outbox.producers.ProcessEngineJmsProducer
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.jms.core.JmsTemplate

@Deprecated("Asynchronous mode is deprecated and will be removed in 2026.06.")
@Configuration
@ConditionalOnProperty(name = ["mgmtp.a12.workflows.extension.asynchronous-mode.enabled"], havingValue = "true")
class OutboxConfiguration(
    private val jmsTemplate: JmsTemplate,
    private val processEngineClient: ProcessEngineClient,
) {

    @Bean
    fun orderingByBusinessKeyPostProcessor() = OrderingByBusinessKeyPostProcessor()

    @Bean
    @Primary
    fun processEngineJmsProducer(orderingPostProcessor: OrderingByBusinessKeyPostProcessor): ProcessEngineOperationBroker = ProcessEngineJmsProducer(jmsTemplate, orderingPostProcessor)

    @Bean
    @ConditionalOnProperty(
        name = ["mgmtp.a12.workflows.extension.asynchronous-mode.consumers.embedded.enabled"],
        havingValue = "true",
        matchIfMissing = true,
    )
    fun jsonRpcConsumer() = JsonRpcConsumer(processEngineClient)
}
