/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.bpmn

import com.mgmtp.a12.model.workflows.migration.WorkflowsMigrator
import com.mgmtp.a12.model.workflows.migration.bpmn.accessor.BPMNVersionAccessor
import com.mgmtp.a12.model.workflows.migration.bpmn.validation.BPMNModelValidator
import com.mgmtp.a12.model.workflows.migration.config.ClasspathMigratorConfigLocator
import com.mgmtp.a12.model.workflows.migration.validation.JDomSchemaValidator

/**
 * Pre-configured [WorkflowsMigrator.Builder] for BPMN model migration.
 *
 * Sets up the [BPMNVersionAccessor], the classpath-based config locator, the BPMN XML schema
 * validator, and the BPMN model validator. Callers only need to supply the source and target
 * model versions.
 *
 * Example usage:
 * ```kotlin
 * val migrator = BPMNMigratorBuilder("10.0.0", "11.0.0").build()
 * val result = migrator.migrate(myStreamSource)
 * ```
 *
 * @param sourceModelVersion the version of the input BPMN model
 * @param targetModelVersion the desired target version, or `null` to migrate to the latest version
 */
class BPMNMigratorBuilder(sourceModelVersion: String, targetModelVersion: String?) : WorkflowsMigrator.Builder() {

    companion object {
        private const val BPMN_SCHEMA_PREFIX = "bpmn/schema/"
    }

    init {
        withVersionAccessor(BPMNVersionAccessor(sourceModelVersion, targetModelVersion))
        withConfigLocator(ClasspathMigratorConfigLocator("xml/config/BPMNMigratorConfig.xml"))
        val classLoader = BPMNModelValidator::class.java.getClassLoader()
        classLoader.getResource("validation/quirks.regex").openStream().use { quirksStream ->
            withSchemaValidator(
                JDomSchemaValidator(
                    arrayOf(
                        classLoader.getResource(BPMN_SCHEMA_PREFIX + "BPMN20.xsd"),
                        classLoader.getResource(BPMN_SCHEMA_PREFIX + "BPMNDI.xsd"),
                        classLoader.getResource(BPMN_SCHEMA_PREFIX + "DC.xsd"),
                        classLoader.getResource(BPMN_SCHEMA_PREFIX + "DI.xsd"),
                        classLoader.getResource(BPMN_SCHEMA_PREFIX + "Semantic.xsd"),
                    ),
                    quirksStream,
                ),
            )
        }
        withModelValidator(BPMNModelValidator())
    }
}
