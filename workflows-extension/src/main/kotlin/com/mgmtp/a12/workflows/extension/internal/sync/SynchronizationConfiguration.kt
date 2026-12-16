/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.sync

import com.mgmtp.a12.dataservices.model.document.persistence.DocumentModelLoader
import com.mgmtp.a12.workflows.engine.client.internal.ProcessEngineClient
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@ConditionalOnProperty(name = ["mgmtp.a12.workflows.extension.automaticSynchronization.enabled"], havingValue = "true")
class SynchronizationConfiguration(
    private val documentModelLoader: DocumentModelLoader,
    private val processEngineClient: ProcessEngineClient,
    private val workflowsDocumentModelWalker: WorkflowsDocumentModelWalker,
) {

    @Bean
    fun synchronizationHandler(): SynchronizationHandler = SynchronizationHandler(documentModelLoader, processEngineClient, workflowsDocumentModelWalker)

    @Bean
    fun synchronizationListeners(synchronizationHandler: SynchronizationHandler): SynchronizationListeners = SynchronizationListeners(synchronizationHandler)
}
