/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.config

import com.mgmtp.a12.workflows.client.internal.operation.InternalOperationConstants.CREATE_METADATA_OPERATION
import com.mgmtp.a12.workflows.client.internal.operation.InternalOperationConstants.REMOVE_METADATA_OPERATION
import com.mgmtp.a12.workflows.client.internal.operation.InternalOperationConstants.SET_STATUS_OPERATION
import jakarta.servlet.ServletContext
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.web.servlet.ServletContextInitializer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AllowedRpcOperationsConfig {

    @Value("\${mgmtp.a12.dataservices.json-rpc.allowed-operations}")
    lateinit var allowedOperations: String

    @Bean
    fun configureAllowedRpcOperations(): ServletContextInitializer = ServletContextInitializer { servletContext: ServletContext ->
        if (allowedOperations == "*") {
            return@ServletContextInitializer
        }
        if (!allowedOperations.contains(CREATE_METADATA_OPERATION)) {
            allowedOperations = "$allowedOperations,$CREATE_METADATA_OPERATION"
        }
        if (!allowedOperations.contains(REMOVE_METADATA_OPERATION)) {
            allowedOperations = "$allowedOperations,$REMOVE_METADATA_OPERATION"
        }
        if (!allowedOperations.contains(SET_STATUS_OPERATION)) {
            allowedOperations = "$allowedOperations,$SET_STATUS_OPERATION"
        }
        servletContext.setInitParameter("mgmtp.a12.dataservices.jsonRpc.allowedOperations", allowedOperations)
    }
}
