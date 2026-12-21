/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.event.taskcreate

import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.workflows.engine.internal.util.MetadataRetriever
import com.mgmtp.a12.workflows.engine.internal.util.ProcessEngineVariableNames.DOCUMENT_REFERENCE_VARIABLE
import com.mgmtp.a12.workflows.engine.internal.util.ProcessEngineVariableNames.NEW_DOC_REF_VARIABLE
import com.mgmtp.a12.workflows.engine.internal.util.getVariableAsStringOrEmpty
import com.mgmtp.a12.workflows.engine.internal.util.setOutputVariable
import com.mgmtp.a12.workflows.engine.internal.utils.service.rpc.DataServicesRpcFacade
import com.mgmtp.a12.workflows.shared.dtos.ProcessMetadata
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.cibseven.bpm.engine.delegate.DelegateTask

class CreateMetadataHandler(
    private val rpcFacade: DataServicesRpcFacade,
    private val metadataRetriever: MetadataRetriever,
) {

    fun createDocumentMetadataByTask(delegateTask: DelegateTask) {
        logger().info("Triggered for task [${delegateTask.name}]")

        val metadata: ProcessMetadata = metadataRetriever.retrieveMetadata(delegateTask)

        val docRefString = delegateTask.getVariableAsStringOrEmpty(DOCUMENT_REFERENCE_VARIABLE)

        if (docRefString.isEmpty()) {
            val response = rpcFacade.tryCreateMetadata(null, metadata)
            val newDocRef = response.result.findValue("docRef").asText()
            delegateTask.setOutputVariable(NEW_DOC_REF_VARIABLE, newDocRef)
        } else {
            val docRef = DocumentReference(docRefString)
            rpcFacade.tryCreateMetadata(docRef, metadata)
        }
    }
}
