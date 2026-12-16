/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.utils

import com.mgmtp.a12.model.workflows.migration.exception.MigrationException
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationError
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationInfo
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationLogger

class TestMigrationLogger : MigrationLogger {
    override fun addError(migrationError: MigrationError) = throw MigrationException(migrationError)
    override fun addInfo(migrationInfo: MigrationInfo) = println("${migrationInfo.elementId} - ${migrationInfo.message}")
}
