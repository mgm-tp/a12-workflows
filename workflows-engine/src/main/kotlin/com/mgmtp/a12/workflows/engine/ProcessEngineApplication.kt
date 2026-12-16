/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine

import com.mgmtp.a12.workflows.engine.internal.defaultDateFormat
import jakarta.servlet.ServletContext
import org.cibseven.bpm.engine.rest.CustomJacksonDateFormatListener
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.boot.web.servlet.ServletContextInitializer
import org.springframework.context.annotation.Bean

/**
 * Spring Boot entry point of the Workflows Engine: an embedded CIB 7 process engine with the
 * Workflows delegates and task listeners.
 *
 * Component and configuration-properties scanning cover all of `com.mgmtp.a12.workflows`, so
 * beans of every Workflows module on the classpath are registered. The
 * [ServletContextInitializer] makes the CIB 7 REST API serialize dates in the Workflows date
 * format.
 */
@ConfigurationPropertiesScan
@SpringBootApplication(
    scanBasePackages = ["com.mgmtp.a12.workflows"],
)
class ProcessEngineApplication {

    @Bean
    fun initializer(): ServletContextInitializer = ServletContextInitializer { servletContext: ServletContext ->
        servletContext.addListener(CustomJacksonDateFormatListener())
        servletContext.setInitParameter("org.cibseven.bpm.engine.rest.jackson.dateFormat", defaultDateFormat.toPattern())
    }
}

/** Starts the Workflows Engine as a standalone Spring Boot application. */
fun main(args: Array<String>) {
    runApplication<ProcessEngineApplication>(*args)
}
