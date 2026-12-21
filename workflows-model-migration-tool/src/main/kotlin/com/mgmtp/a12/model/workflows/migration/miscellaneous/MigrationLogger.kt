/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.miscellaneous

/**
 * Receives errors and informational messages produced during a migration run.
 *
 * Migration steps use this interface to report problems and progress without throwing exceptions
 * immediately. The collected messages are available on [MigrationResult] once the run completes.
 */
interface MigrationLogger {

    /** Records an error; the run's [MigrationResult] becomes [MigrationResultType.FAILED]. */
    fun addError(migrationError: MigrationError)

    /** Records an informational message; does not affect the result type. */
    fun addInfo(migrationInfo: MigrationInfo)
}
