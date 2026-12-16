/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.event.taskdelete

import com.mgmtp.a12.workflows.engine.internal.utils.service.rpc.DataServicesRpcFacade
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class TaskDeleteConfig {

    @Bean
    fun taskDeleteListener(removeMetadataHandler: RemoveMetadataHandler) = TaskDeleteListener(removeMetadataHandler)

    @Bean
    fun taskDeleteHandler(rpcFacade: DataServicesRpcFacade) = RemoveMetadataHandler(rpcFacade)
}
