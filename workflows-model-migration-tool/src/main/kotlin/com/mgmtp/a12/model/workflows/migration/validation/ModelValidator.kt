/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.validation

import com.mgmtp.a12.model.workflows.migration.exception.MigrationException
import org.jdom2.Document

/**
 * Determines whether the specified model is a A12 model or not.
 */
interface ModelValidator {
    /**
     * Checks if document seems to be a correct XML Document representing the A12 model.
     *
     * @param modelDocument XML document of model
     * @param modelVersion version of the model to validate against
     * @throws MigrationException the migration exception if the document does not seem to be a A12 configuration.
     */
    @Throws(MigrationException::class)
    fun validate(modelDocument: Document?, modelVersion: String?)
}
