/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.event.rollback

import com.fasterxml.jackson.databind.ObjectMapper
import com.mgmtp.a12.workflows.engine.internal.util.MetadataRetriever
import com.mgmtp.a12.workflows.engine.internal.utils.service.rpc.DataServicesRpcFacade
import org.cibseven.bpm.engine.TaskService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class TransactionRollbackListenerConfiguration(
    private val taskService: TaskService,
    private val rpcFacade: DataServicesRpcFacade,
    private val metadataRetriever: MetadataRetriever,
    private val objectMapper: ObjectMapper,
) {

    @Bean
    fun transactionRollbackListener() = TransactionRollbackListener(taskService, rpcFacade, metadataRetriever, objectMapper)
}
