/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.step

import com.mgmtp.a12.model.workflows.migration.config.types.MigrationStepConfigType

/**
 * Convenient base class for implementing [MigrationStep].
 *
 * Reads [sourceModelVersion] and [targetModelVersion] directly from the provided
 * [stepConfigType], so subclasses only need to implement
 * [DocumentTransformer.execute].
 *
 * @param stepConfigType configuration that carries the source and target model versions
 */
abstract class BaseMigrationStep protected constructor(private val stepConfigType: MigrationStepConfigType) : MigrationStep {

    override val sourceModelVersion: String
        get() = stepConfigType.sourceModelVersion
    override val targetModelVersion: String
        get() = stepConfigType.targetModelVersion
}
