/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.document

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.workflows.engine.internal.utils.service.rpc.DataServicesRpcFacade
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.springframework.stereotype.Component

@Component
class CreateDocumentService(private val rpcFacade: DataServicesRpcFacade) {

    fun createDocument(documentModelName: String): DocumentReference {
        logger().info("Creating document for model $documentModelName")
        val emptyDocumentNode = jacksonObjectMapper().createObjectNode()
        return rpcFacade.tryCreateDocument(emptyDocumentNode, documentModelName)
    }
}
