/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.module.SimpleModule
import com.fasterxml.jackson.module.kotlin.kotlinModule
import com.mgmtp.a12.dataservices.document.internal.KernelDocumentSerializer
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder

@Configuration
class ObjectMapperConfiguration {

    @Bean
    fun objectMapper(
        @Qualifier("dataServicesJacksonCustomizer") dataServicesJacksonCustomizer: Jackson2ObjectMapperBuilderCustomizer,
        builder: Jackson2ObjectMapperBuilder,
        kernelDocumetSerialzer: KernelDocumentSerializer,
    ): ObjectMapper {
        dataServicesJacksonCustomizer.customize(builder)
        return builder
            .modulesToInstall(kotlinModule())
            .modulesToInstall(SimpleModule().addSerializer(DocumentV2::class.java, kernelDocumetSerialzer))
            .build<ObjectMapper>()
    }
}
