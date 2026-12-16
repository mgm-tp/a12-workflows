/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.setstatus

import com.mgmtp.a12.dataservices.document.DocumentReference
import com.mgmtp.a12.workflows.engine.internal.utils.service.rpc.DataServicesRpcFacade
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test

private class SetStatusServiceTest {

    val rpcFacade: DataServicesRpcFacade = mockk(relaxed = true)

    val service = SetStatusService(rpcFacade)

    companion object {
        const val PATH = "/group1/group2/field1"
        const val NEW_VALUE = "newValue"
        val docRef = DocumentReference("Test/1")
        val repetitions = intArrayOf(1, 2, 1)
    }

    @Test
    fun `should make a SET_STATUS RPC request with given parameters`() {
        // when
        service.setStatus(docRef, PATH, repetitions, NEW_VALUE)

        // then
        verify(exactly = 1) { rpcFacade.trySetStatus(docRef, PATH, repetitions, NEW_VALUE) }
    }
}
