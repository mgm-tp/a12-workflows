/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.operation

import com.googlecode.jsonrpc4j.JsonRpcParam
import com.mgmtp.a12.dataservices.common.exception.NotFoundException
import com.mgmtp.a12.dataservices.document.DataServicesDocument
import com.mgmtp.a12.dataservices.document.DataServicesDocumentFactory
import com.mgmtp.a12.dataservices.document.DocumentPart
import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.dataservices.document.DocumentService
import com.mgmtp.a12.dataservices.document.persistence.DocumentComputationStrategy
import com.mgmtp.a12.dataservices.document.persistence.DocumentValidationStrategy
import com.mgmtp.a12.dataservices.document.persistence.IDocumentRepository
import com.mgmtp.a12.dataservices.rpc.RemoteOperation
import com.mgmtp.a12.kernel.md.document.apiV2.DocumentPointer
import com.mgmtp.a12.uaa.authorization.DecisionContext
import com.mgmtp.a12.workflows.client.internal.operation.InternalOperationConstants.SET_STATUS_OPERATION
import com.mgmtp.a12.workflows.extension.internal.exception.WorkflowsRpcException
import com.mgmtp.a12.workflows.extension.internal.exception.WorkflowsRpcExceptionHandler
import com.mgmtp.a12.workflows.extension.internal.operation.workarounds.WorkaroundToCreateDocumentMetadata
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import kotlin.jvm.optionals.getOrNull

@Component
@RemoteOperation(name = SET_STATUS_OPERATION)
class SetStatusOperation(
    private val documentRepository: IDocumentRepository,
    private val workaroundToCreateDocumentMetadata: WorkaroundToCreateDocumentMetadata,
    private val dataServicesDocumentFactory: DataServicesDocumentFactory,
    private val documentService: DocumentService,
    private val exceptionHandler: WorkflowsRpcExceptionHandler,
) {

    @PreAuthorize("hasUAAPermission('Document Update')")
    @Transactional("dsTransactionManager")
    fun rpc(
        @DecisionContext("docRef") @JsonRpcParam("docRef") docRef: DocumentReference,
        @DecisionContext("documentPart") @JsonRpcParam("documentPart") documentPart: DocumentPart,
    ) {
        try {
            logger().info(
                "{} called with parameters [docRef={}].",
                SET_STATUS_OPERATION,
                docRef,
            )
            logger().debug(
                "{} called with updatedDocument [docRef={}, documentPart={}]",
                SET_STATUS_OPERATION,
                docRef,
                documentPart,
            )

            val oldDocument = documentRepository.findByDocumentReference(docRef).getOrNull() ?: throw NotFoundException(
                "Updating document without validation failed, document not found for [docRef=$docRef]",
            )
            updateDocument(oldDocument, documentPart)
        } catch (e: Exception) {
            logger().debug(e.stackTraceToString())
            exceptionHandler.handleWorkflowsRpcException(WorkflowsRpcException(e, SET_STATUS_OPERATION, docRef = docRef))
        }
        logger().debug("{} is completed.", SET_STATUS_OPERATION)
    }

    private fun updateDocument(oldDocument: DataServicesDocument, documentPart: DocumentPart) {
        val originalDocument = oldDocument.kernelDocument
        val documentWithModifiedField = originalDocument.withFieldValue(DocumentPointer.of(documentPart.path, documentPart.repetitions.toList()), documentPart.value)
        val documentWithUpdatedMetadata = workaroundToCreateDocumentMetadata.enrichDocumentWithUpdateMetadata(originalDocument, documentWithModifiedField, oldDocument.metadata.docRef)

        documentService.update(
            oldDocument.metadata.docRef,
            documentWithUpdatedMetadata,
            null,
            DocumentValidationStrategy.NO_VALIDATION,
            DocumentComputationStrategy.DEFAULT_CONFIGURATION,
        )
        val updatedDocument = dataServicesDocumentFactory.newDataServicesDocument(documentWithUpdatedMetadata)
        documentRepository.update(updatedDocument)
    }
}
