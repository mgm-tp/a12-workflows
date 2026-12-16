/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.shared.dtos

import java.io.Serializable

/**
 * Payload of the engine's message endpoint: correlates a BPMN message to a process instance.
 *
 * @property messageName name of the BPMN message as defined in the process model
 * @property businessKey business key the message is correlated by
 * @property processInstanceId optional additional correlation criterion when several instances
 *   share [businessKey]
 * @property processVariables optional process variables passed along with the message
 */
data class MessageDto(
    val messageName: String,
    val businessKey: String,
    val processInstanceId: String?,
    val processVariables: Map<String, ProcessEngineVariable<*>> = emptyMap(),
) : Serializable
