/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.event.taskdelete

import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.workflows.engine.internal.util.ProcessEngineVariableNames.DOCUMENT_REFERENCE_VARIABLE
import com.mgmtp.a12.workflows.engine.internal.util.ProcessEngineVariableNames.NEW_DOC_REF_VARIABLE
import com.mgmtp.a12.workflows.engine.internal.util.getVariableAsStringOrEmpty
import com.mgmtp.a12.workflows.engine.internal.utils.service.rpc.DataServicesRpcFacade
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.cibseven.bpm.engine.delegate.DelegateTask

/**
 * RemoveMetdataHandler removes the metadata inside a document if the corresponding task is canceled instead of completed.
 * This handler is only invoked if a task is canceled.
 */
class RemoveMetadataHandler(private val rpcFacade: DataServicesRpcFacade) {

    fun removeDocumentMetadataByTask(delegateTask: DelegateTask) {
        logger().info("TaskHandler.OnDelete for task ${delegateTask.id} was triggered")

        var docRefString = delegateTask.getVariableAsStringOrEmpty(DOCUMENT_REFERENCE_VARIABLE)
        if (docRefString.isEmpty()) {
            docRefString = delegateTask.getVariableAsStringOrEmpty(NEW_DOC_REF_VARIABLE)
        }
        val documentReference = DocumentReference(docRefString)

        rpcFacade.tryRemoveMetadata(documentReference)
    }
}
