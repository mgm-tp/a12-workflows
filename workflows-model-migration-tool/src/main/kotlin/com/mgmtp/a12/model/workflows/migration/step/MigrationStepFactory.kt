/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.step

import com.mgmtp.a12.model.workflows.migration.config.types.MigrationStepConfigType

/**
 * Creates [MigrationStep] instances from their configuration entries while the migration chain
 * is built.
 */
interface MigrationStepFactory {

    /**
     * Creates the [MigrationStep] for [stepConfig].
     *
     * The default implementation instantiates the configured class reflectively and fails with
     * error type `STEP_UNSUPPORTED_TYPE` when that is not possible.
     */
    fun create(stepConfig: MigrationStepConfigType?): MigrationStep?
}
