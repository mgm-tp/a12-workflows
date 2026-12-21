/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.step

/**
 * A single model migration step that transforms a document from one version to the next.
 *
 * Implement this interface to add a custom migration step. The step is identified by its
 * [sourceModelVersion] and [targetModelVersion] pair; the migration engine uses these to select
 * and order steps when building the migration chain.
 *
 * @see BaseMigrationStep for a convenient base implementation
 * @see MigrationStepFactory for how to register and create steps
 */
interface MigrationStep : DocumentTransformer {

    /** The model version that this step accepts as input. */
    val sourceModelVersion: String

    /** The model version that this step produces as output. */
    val targetModelVersion: String
}
