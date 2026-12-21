/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.step

import com.mgmtp.a12.model.workflows.migration.config.types.MigrationStepConfigType
import com.mgmtp.a12.model.workflows.migration.exception.MigrationException
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationError
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationErrorType
import java.lang.reflect.InvocationTargetException

/**
 * Creates new MigrationStep instance from configured class name of bean.
 */
internal class DefaultMigrationStepFactory : MigrationStepFactory {
    /**
     * Creates a migration step instance configured in BPMNMigratorConfig.xml.
     *
     * @param stepConfig the step config
     * @return the migration step
     */
    override fun create(stepConfig: MigrationStepConfigType?): MigrationStep {
        val clazzName = stepConfig?.bean?.clazz
        try {
            val stepClazz = Class.forName(clazzName)
            // noinspection unchecked
            val stepConstructor = stepClazz.getConstructor(MigrationStepConfigType::class.java)
            val step = stepConstructor.newInstance(stepConfig)
            if (step is MigrationStep) {
                return step
            }
            throw MigrationException(
                MigrationError(
                    MigrationErrorType.STEP_UNSUPPORTED_TYPE,
                    message = "Current migration step '$clazzName' is not a sub class of '${MigrationStep::class.java.getName()}'",
                ),
            )
        } catch (e: ClassNotFoundException) {
            throw buildMigrationExceptionStepUnsupportedType(stepConfig.toString(), e.message)
        } catch (e: InvocationTargetException) {
            throw buildMigrationExceptionStepUnsupportedType(stepConfig.toString(), e.message)
        } catch (e: IllegalAccessException) {
            throw buildMigrationExceptionStepUnsupportedType(stepConfig.toString(), e.message)
        } catch (e: InstantiationException) {
            throw buildMigrationExceptionStepUnsupportedType(stepConfig.toString(), e.message)
        } catch (e: NoSuchMethodException) {
            throw buildMigrationExceptionStepUnsupportedType(stepConfig.toString(), e.message)
        }
    }

    private fun buildMigrationExceptionStepUnsupportedType(
        clazzName: String,
        migrationStepClazzName: String?,
    ): MigrationException = MigrationException(
        MigrationError(
            MigrationErrorType.STEP_UNSUPPORTED_TYPE,
            message = "Current migration step '$clazzName' is not a sub class of '$migrationStepClazzName'",
        ),
    )
}
