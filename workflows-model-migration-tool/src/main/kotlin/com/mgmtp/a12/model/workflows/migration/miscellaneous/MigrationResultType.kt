/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.miscellaneous

/**
 * Overall outcome of a model migration run, carried by [MigrationResult.type].
 */
enum class MigrationResultType {
    /** The migration completed without errors. */
    SUCCESSFUL,

    /** The migration encountered at least one error; see [MigrationResult.errors] for details. */
    FAILED,

    /** The model is already at the current model version of the migration configuration. */
    NOT_REQUIRED,
}
