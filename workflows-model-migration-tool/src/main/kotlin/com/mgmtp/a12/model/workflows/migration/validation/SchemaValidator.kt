/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.validation

import com.mgmtp.a12.model.workflows.migration.exception.MigrationException
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationLogger
import org.jdom2.Document
import java.io.IOException

/**
 * XML schema validator. Validates a DOM document of A12 model.
 *
 */
interface SchemaValidator {
    /**
     * Checks if document is valid against the given XML schema
     *
     * @param modelDocument   XML document of model
     * @param migrationLogger the migration logger
     * @throws MigrationException if a structure of model document is not valid
     */
    @Throws(MigrationException::class, IOException::class)
    fun validate(modelDocument: Document?, migrationLogger: MigrationLogger?)
}
