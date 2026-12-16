/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.accessor

/**
 * Provides the source and target model versions for a migration run.
 *
 * Implementations determine which model version the input document is expected to be in and
 * which version it should be migrated to. When [targetModelVersion] is `null` the migrator
 * migrates to the latest known version.
 */
interface VersionAccessor {
    /** The model version of the input document. */
    var sourceModelVersion: String

    /** The desired target model version, or `null` to migrate to the latest version. */
    val targetModelVersion: String?
}
