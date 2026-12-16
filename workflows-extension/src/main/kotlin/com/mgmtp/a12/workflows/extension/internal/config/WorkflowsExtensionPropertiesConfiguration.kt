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

    inner class Extension {
        var automaticSynchronization = AutomaticSynchronization()
        inner class AutomaticSynchronization {
            var enabled = false
        }
    }
}
