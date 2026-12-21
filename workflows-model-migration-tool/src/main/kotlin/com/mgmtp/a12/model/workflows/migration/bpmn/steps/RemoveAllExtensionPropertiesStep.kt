/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.bpmn.steps

import com.mgmtp.a12.model.workflows.migration.accessor.ElementQuery
import com.mgmtp.a12.model.workflows.migration.bpmn.validation.BPMNModelValidator
import com.mgmtp.a12.model.workflows.migration.config.types.MigrationStepConfigType
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationError
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationErrorType
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationInfo
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationLogger
import com.mgmtp.a12.model.workflows.migration.step.BaseMigrationStep
import org.jdom2.Document

class RemoveAllExtensionPropertiesStep(migrationStepConfig: MigrationStepConfigType) : BaseMigrationStep(migrationStepConfig) {

    override fun execute(document: Document, migrationLogger: MigrationLogger) {
        val query = ElementQuery.createForBPMN(document.getRootElement())
        val camundaPropertiesList = query.byXpath("//bpmn:extensionElements/camunda:properties")
        for (camundaProperties in camundaPropertiesList) {
            val extensionProperties =
                camundaProperties.getChildren("property", BPMNModelValidator.NS_CAMUNDA).toList()
            for (extensionProperty in extensionProperties) {
                val propertyName = extensionProperty.getAttribute("name").value
                val removed = camundaProperties.removeContent(extensionProperty)
                if (removed) {
                    migrationLogger
                        .addInfo(
                            MigrationInfo(propertyName, "Successfully removed extension property"),
                        )
                } else {
                    migrationLogger
                        .addError(
                            MigrationError(
                                MigrationErrorType.STEP_MIGRATION_ERROR,
                                propertyName,
                                "Extension property could not be removed from the bpmn model\"",
                            ),
                        )
                }
            }
        }
    }
}
