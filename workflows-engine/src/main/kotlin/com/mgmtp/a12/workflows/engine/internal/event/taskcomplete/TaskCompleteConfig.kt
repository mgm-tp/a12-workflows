/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.event.taskcomplete

import com.mgmtp.a12.workflows.engine.internal.utils.service.rpc.DataServicesRpcFacade
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class TaskCompleteConfig {

    @Bean
    fun taskCompleteListener(taskCompleteHandler: TaskCompleteHandler) = TaskCompleteListener(taskCompleteHandler)

    @Bean
    fun taskCompleteHandler(rpcFacade: DataServicesRpcFacade) = TaskCompleteHandler(rpcFacade)
}
