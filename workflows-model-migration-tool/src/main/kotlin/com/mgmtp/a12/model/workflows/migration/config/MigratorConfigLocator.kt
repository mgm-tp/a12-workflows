/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.config

import java.io.InputStream

/**
 * Strategy for locating the migrator XML configuration file.
 *
 * The migrator configuration describes the available migration steps and their ordering.
 * Implement this interface to load the configuration from a custom location (e.g. classpath,
 * file system, or remote store).
 *
 * @see ClasspathMigratorConfigLocator for a default classpath-based implementation
 */
interface MigratorConfigLocator {

    /**
     * Locates and opens the migrator configuration as an [InputStream].
     *
     * @return the configuration stream, or `null` if the configuration could not be found
     */
    fun locate(): InputStream?
}
