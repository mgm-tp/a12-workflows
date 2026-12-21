/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.client.internal

import com.mgmtp.a12.workflows.shared.dtos.ProcessEngineVariable

/**
 * ProcessEngineClient interface provides Process Engine functionality
 */
interface ProcessEngineClient : ProcessEngineOperationBroker {

    fun updateTask(
        taskId: String,
        variables: Map<String, ProcessEngineVariable<*>> = emptyMap(),
    )

    fun getVariables(taskId: String): Map<String, ProcessEngineVariable<*>>
}
