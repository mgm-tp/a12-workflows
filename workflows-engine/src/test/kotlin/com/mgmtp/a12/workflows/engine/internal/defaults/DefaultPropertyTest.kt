/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.defaults

import io.kotest.matchers.shouldBe
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.core.io.ClassPathResource
import java.util.*

private class DefaultPropertyTest {

    companion object {
        val configProps = Properties().apply { load(ClassPathResource("process-engine-defaults.properties").inputStream) }

        @JvmStatic
        fun expectedProperties() = listOf<Arguments>(
            Arguments.of("camunda.bpm.admin-user.id", null),
            Arguments.of("camunda.bpm.admin-user.password", null),
            Arguments.of("spring.jersey.application-path", "engine-rest"),

            // Camunda's default history level is decreased to avoid huge database size
            Arguments.of("camunda.bpm.history-level-default", "AUDIT"),
            Arguments.of("camunda.bpm.history-level", "AUDIT"),

            // Default date format must match A12 date format
            Arguments.of("spring.jackson.date-format", "yyyy-MM-dd'T'HH:mm:ss"),

            // INFO is GDPR-compliant per engine log analysis (A12WF-1657)
            Arguments.of("logging.level.root", "INFO"),

            // Actuator should be off by default for security
            // Not working for now as CIB 7 sets this to true, but it is not part of our configuration -> not tested
//            Arguments.of("management.endpoints.access.default", "none"),
            Arguments.of("management.health.ldap.enabled", "false"),
        )
    }

    @ParameterizedTest
    @MethodSource("expectedProperties")
    fun `should set desired default properties`(propertyUnderTest: String, expectedValue: String?) {
        // then
        configProps.getProperty(propertyUnderTest) shouldBe expectedValue
    }
}
