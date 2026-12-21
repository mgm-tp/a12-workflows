/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.operation.workarounds

import com.mgmtp.a12.dataservices.authorization.internal.UaaConnector
import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.dataservices.document.internal.MetadataUtils
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class WorkaroundToCreateDocumentMetadata(
    private val metadataUtils: MetadataUtils,
) {

    fun enrichDocumentWithCreateMetadata(
        document: DocumentV2,
        documentReference: DocumentReference?,
    ): DocumentV2 {
        logger().info(
            "Enriching document with create metadata for the following document [docRef={}]",
            documentReference,
        )
        val currentUser = UaaConnector.getCurrentUserName()
        val currentTime = Instant.now()

        val documentWithMetadata = metadataUtils.createDocumentMetadata(
            document,
            documentReference,
            currentUser,
            currentTime,
            null,
        )
        logger().info("Document is enriched [docRef={}].", documentReference)
        return documentWithMetadata
    }

    fun enrichDocumentWithUpdateMetadata(
        originalDocument: DocumentV2,
        modifiedDocument: DocumentV2,
        documentReference: DocumentReference?,
    ): DocumentV2 {
        logger().debug("Enriching document with update metadata [docRef={}].", documentReference)
        val currentUser = UaaConnector.getCurrentUserName()
        val currentTime = Instant.now()

        val updatedDocument = metadataUtils.updateDocumentMetadata(
            originalDocument,
            modifiedDocument,
            currentUser,
            currentTime,
        )

        logger().debug("Document is enriched [docRef={}].", documentReference)
        return updatedDocument
    }
}
