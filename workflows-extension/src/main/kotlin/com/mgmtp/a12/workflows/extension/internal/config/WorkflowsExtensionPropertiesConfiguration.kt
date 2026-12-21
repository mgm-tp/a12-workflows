/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.config

import com.mgmtp.a12.dataservices.configuration.ExposePropertiesToActuator
import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("mgmtp.a12.workflows")
@ExposePropertiesToActuator
class WorkflowsExtensionPropertiesConfiguration {

    var extension = Extension()
    var automaticSynchronization = AutomaticSynchronization()

    inner class Extension {
        @Deprecated("Asynchronous mode is deprecated and will be removed in 2026.06.")
        var asynchronousMode = AsynchronousMode()

        @Deprecated("Asynchronous mode is deprecated and will be removed in 2026.06.")
        inner class AsynchronousMode {
            @Deprecated("Asynchronous mode is deprecated and will be removed in 2026.06.")
            var enabled = false
        }
    }

    inner class AutomaticSynchronization {
        var enabled = false
    }
}
