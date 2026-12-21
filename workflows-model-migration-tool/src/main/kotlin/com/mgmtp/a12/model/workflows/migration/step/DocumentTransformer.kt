/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.step

import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationLogger
import org.jdom2.Document

interface DocumentTransformer {
    /**
     * Transforms the given dom document.
     *
     * @param document        the document
     * @param migrationLogger the logger to report occurred errors and infos
     */
    fun execute(document: Document, migrationLogger: MigrationLogger)
}
