/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.sync

import com.mgmtp.a12.dataservices.document.DataServicesDocument
import com.mgmtp.a12.dataservices.model.document.persistence.internal.DocumentModelLoader
import com.mgmtp.a12.workflows.engine.client.internal.ProcessEngineClient
import com.mgmtp.a12.workflows.shared.logging.utils.logger

class SynchronizationHandler(
    private val documentModelLoader: DocumentModelLoader,
    private val processEngineClient: ProcessEngineClient,
    private val workflowsDocumentModelWalker: WorkflowsDocumentModelWalker,
) {

    fun propagateValues(dataServicesDocument: DataServicesDocument, taskId: String) {
        val documentModelName = dataServicesDocument.metadata.docRef.documentModelName
        val documentModel = documentModelLoader.loadModel(documentModelName)
        val (modificationMap) = workflowsDocumentModelWalker.collectSyncAnnotatedFields(
            documentModel,
            dataServicesDocument.kernelDocument,
        )

        try {
            processEngineClient.updateTask(taskId, modificationMap)
        } catch (e: Exception) {
            logger().debug(e.stackTraceToString())
            // Ignore exception here, should only happen in case of task deletion, completion, or creation
            // Quickfix for A12-15340
        }
    }
}
