/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.client.internal

import com.mgmtp.a12.workflows.shared.dtos.MessageDto
import com.mgmtp.a12.workflows.shared.dtos.ProcessEngineVariable

/**
 * ProcessEngineOperationBroker interface provides common Process Engine operations.
 */
interface ProcessEngineOperationBroker {

    fun startProcessInstance(
        processDefinitionKey: String,
        businessKey: String = "",
        variables: Map<String, ProcessEngineVariable<*>> = emptyMap(),
    )

    fun completeTask(taskId: String, businessKey: String, variables: Map<String, ProcessEngineVariable<*>> = emptyMap())
    fun assign(taskId: String, businessKey: String, assignee: String)
    fun sendMessage(message: MessageDto)
}
