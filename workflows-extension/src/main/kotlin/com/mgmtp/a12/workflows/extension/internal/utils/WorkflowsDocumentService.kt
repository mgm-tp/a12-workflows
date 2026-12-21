/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.utils

import com.mgmtp.a12.dataservices.common.exception.NotFoundException
import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.dataservices.document.DocumentService
import com.mgmtp.a12.dataservices.exception.ExceptionKeys
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2
import org.springframework.stereotype.Component
import java.util.function.Supplier

@Component
class WorkflowsDocumentService(
    private val documentService: DocumentService,
) {

    fun loadDocument(documentReference: DocumentReference): DocumentV2 {
        val dataServicesDocument = documentService.load(documentReference)
            .orElseThrow(
                Supplier {
                    NotFoundException(
                        ExceptionKeys.DOCUMENT_NOT_FOUND_ERROR_KEY,
                        String.format("Document [%s] not found", documentReference),
                    )
                },
            )
        return dataServicesDocument.kernelDocument
    }
}
