/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.setstatus

import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.workflows.engine.internal.utils.service.rpc.DataServicesRpcFacade
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.springframework.stereotype.Component

@Component
class SetStatusService(private val rpcFacade: DataServicesRpcFacade) {

    fun setStatus(
        documentReference: DocumentReference,
        pathToField: String,
        repetitions: IntArray,
        newValue: Any,
    ) {
        logger().info("Setting status for [docRef={}]", documentReference)
        logger().debug("Setting status [pathToField={}, value={}", pathToField, newValue)
        rpcFacade.trySetStatus(documentReference, pathToField, repetitions, newValue)
    }
}
