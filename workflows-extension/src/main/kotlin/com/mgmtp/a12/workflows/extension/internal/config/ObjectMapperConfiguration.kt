/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.config

import com.mgmtp.a12.dataservices.document.internal.KernelDocumentSerializer
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import tools.jackson.databind.ObjectMapper
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.module.SimpleModule

@Configuration
class ObjectMapperConfiguration {

    @Bean
    fun objectMapper(
        @Qualifier("jackson3Customizer") dataServicesJacksonCustomizer: JsonMapperBuilderCustomizer,
        builder: JsonMapper.Builder,
        kernelDocumetSerialzer: KernelDocumentSerializer,
    ): ObjectMapper {
        dataServicesJacksonCustomizer.customize(builder)
        return builder
            .addModule(SimpleModule().addSerializer(DocumentV2::class.java, kernelDocumetSerialzer))
            .build()
    }
}
