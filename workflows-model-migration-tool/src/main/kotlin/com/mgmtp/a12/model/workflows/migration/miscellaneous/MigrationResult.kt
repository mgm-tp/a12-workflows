/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.miscellaneous

/**
 * Outcome of a single model migration run; also the [MigrationLogger] steps report into.
 *
 * @property type overall result; [addError] switches it to [MigrationResultType.FAILED]
 * @property errors errors encountered during migration; empty on success
 * @property infos informational messages produced during migration
 * @property sourceModelVersion version of the input document before migration
 * @property targetModelVersion version of the output document after migration
 */
data class MigrationResult(
    var type: MigrationResultType,
    val errors: MutableList<MigrationError> = mutableListOf(),
    val infos: MutableList<MigrationInfo> = mutableListOf(),
    var sourceModelVersion: String = "",
    var targetModelVersion: String = "",
) : MigrationLogger {

    companion object {
        /** Creates a [MigrationResultType.FAILED] result holding only [migrationError]. */
        @JvmStatic
        fun createWithError(migrationError: MigrationError): MigrationResult {
            val migrationResult = MigrationResult(MigrationResultType.FAILED)
            migrationResult.addError(migrationError)
            return migrationResult
        }
    }

    override fun addError(migrationError: MigrationError) {
        type = MigrationResultType.FAILED
        errors.add(migrationError)
    }

    override fun addInfo(migrationInfo: MigrationInfo) {
        infos.add(migrationInfo)
    }
}
