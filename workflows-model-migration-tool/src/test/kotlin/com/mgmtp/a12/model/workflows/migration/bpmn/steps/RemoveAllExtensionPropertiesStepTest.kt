/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.bpmn.steps

import com.mgmtp.a12.model.workflows.migration.accessor.ElementQuery.Companion.createForBPMN
import com.mgmtp.a12.model.workflows.migration.config.types.MigrationStepConfigType
import com.mgmtp.a12.model.workflows.migration.utils.Constants
import com.mgmtp.a12.model.workflows.migration.utils.TestMigrationLogger
import com.mgmtp.a12.model.workflows.migration.utils.XmlUtil.parseModel
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Paths

private class RemoveAllExtensionPropertiesStepTest {

    @Test
    fun `should remove extension properties`() {
        // given
        val stream = Files.newInputStream(Paths.get("${Constants.RESOURCE_PATH}ParallelGatewayProcess.bpmn"))
        val document = parseModel(stream)

        // when
        val migration = RemoveAllExtensionPropertiesStep(MigrationStepConfigType())
        migration.execute(document, TestMigrationLogger())
        val camundaPropertiesList = createForBPMN(document.getRootElement())
            .byXpath("//bpmn:extensionElements/camunda:properties/camunda:property")

        // then
        camundaPropertiesList.size shouldBe 0
    }
}
