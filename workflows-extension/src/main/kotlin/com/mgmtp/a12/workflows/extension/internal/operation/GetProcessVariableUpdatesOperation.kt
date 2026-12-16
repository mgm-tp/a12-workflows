/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.operation

import com.googlecode.jsonrpc4j.JsonRpcParam
import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.dataservices.document.persistence.internal.DefaultDocumentModelResolver
import com.mgmtp.a12.dataservices.rpc.RemoteOperation
import com.mgmtp.a12.uaa.authorization.DecisionContext
import com.mgmtp.a12.workflows.client.internal.operation.InternalOperationConstants.GET_PROCESS_VARIABLE_UPDATES_OPERATION
import com.mgmtp.a12.workflows.extension.internal.exception.WorkflowsRpcException
import com.mgmtp.a12.workflows.extension.internal.exception.WorkflowsRpcExceptionHandler
import com.mgmtp.a12.workflows.extension.internal.sync.WorkflowsDocumentModelWalker
import com.mgmtp.a12.workflows.shared.dtos.FieldUpdatesDto
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import com.mgmtp.a12.dataservices.document.DocumentService as DataServicesDocumentService

@Component
@RemoteOperation(name = GET_PROCESS_VARIABLE_UPDATES_OPERATION)
class GetProcessVariableUpdatesOperation(
    private val defaultDocumentModelResolver: DefaultDocumentModelResolver,
    private val documentService: DataServicesDocumentService,
    private val workflowsDocumentModelWalker: WorkflowsDocumentModelWalker,
    private val exceptionHandler: WorkflowsRpcExceptionHandler,
) {

    @PreAuthorize("hasUAAPermission('GetProcessVariableUpdates')")
    @Transactional("dsTransactionManager")
    fun rpc(
        @DecisionContext("documentReferences") @JsonRpcParam("documentReferences") documentReferences: List<DocumentReference>,
    ): FieldUpdatesDto {
        logger().info(
            "{} called with parameters [docRefs={}]",
            GET_PROCESS_VARIABLE_UPDATES_OPERATION,
            documentReferences,
        )

        try {
            return getProcessVariableUpdatesByDocRefs(documentReferences).also {
                logger().debug("{} is completed.", GET_PROCESS_VARIABLE_UPDATES_OPERATION)
            }
        } catch (e: Exception) {
            logger().debug(e.stackTraceToString())
            throw exceptionHandler.handleWorkflowsRpcException(WorkflowsRpcException(e, GET_PROCESS_VARIABLE_UPDATES_OPERATION))
        }
    }

    private fun getProcessVariableUpdatesByDocRefs(documentReferences: List<DocumentReference>): FieldUpdatesDto {
        val allModifications = mutableMapOf<String, Any?>()

        for (docRef in documentReferences) {
            val documentModel = defaultDocumentModelResolver.getDocumentModelById(docRef.documentModelName)
            val document = documentService.load(docRef).get().kernelDocument
            val (modifications) = workflowsDocumentModelWalker.collectSyncAnnotatedFields(
                documentModel,
                document,
            )
            allModifications += modifications.mapValues { it.value.value }
        }

        return FieldUpdatesDto(allModifications)
    }
}
