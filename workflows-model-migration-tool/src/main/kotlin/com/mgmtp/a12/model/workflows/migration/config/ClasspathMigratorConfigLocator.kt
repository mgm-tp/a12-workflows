/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.config

import org.apache.commons.lang3.Validate
import java.io.InputStream

/**
 * Classpath based implementation of migrator config locator. Locates a configuration file inside current classpath.
 *
 */
class ClasspathMigratorConfigLocator(private val path: String) : MigratorConfigLocator {
    init {
        Validate.notBlank(path, "Path must not be empty!")
    }

    override fun locate(): InputStream? = javaClass.getClassLoader().getResourceAsStream(path)
}
