/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.syncData

import com.fasterxml.jackson.databind.JsonNode
import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.workflows.engine.internal.utils.service.rpc.DataServicesRpcFacade
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.springframework.stereotype.Component

@Component
class SyncAvailableFieldsService(
    private val rpcFacade: DataServicesRpcFacade,
) {

    fun syncAvailableFields(documentReferences: List<DocumentReference>): JsonNode {
        logger().info("Syncing documents ${documentReferences.joinToString()}")
        val response = rpcFacade.tryGetProcessVariableUpdates(documentReferences)
        return response.result
    }
}
