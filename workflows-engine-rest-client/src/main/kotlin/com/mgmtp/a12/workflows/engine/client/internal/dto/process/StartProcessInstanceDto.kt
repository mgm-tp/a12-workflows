/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.client.internal.dto.process

import com.mgmtp.a12.workflows.shared.dtos.ProcessEngineVariable

data class StartProcessInstanceDto(
    val businessKey: String,
    val variables: Map<String, ProcessEngineVariable<*>>?,
)
