/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.document

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.mgmtp.a12.workflows.engine.internal.utils.service.rpc.DataServicesRpcFacade
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test

private class CreateDocumentServiceTest {

    val rpcFacade: DataServicesRpcFacade = mockk(relaxed = true)
    val service = CreateDocumentService(rpcFacade)
    val documentModelName = "TestForCbr_DM"

    @Test
    fun `should call create document operation with given parameters`() {
        // when
        service.createDocument(documentModelName)
        val emptyNode = jacksonObjectMapper().createObjectNode()

        // then
        verify(exactly = 1) { rpcFacade.tryCreateDocument(emptyNode, documentModelName) }
    }
}
