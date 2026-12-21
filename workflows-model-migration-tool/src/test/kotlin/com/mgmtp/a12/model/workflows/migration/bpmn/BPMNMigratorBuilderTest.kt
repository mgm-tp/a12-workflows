/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.bpmn

import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationResult
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationResultType
import com.mgmtp.a12.model.workflows.migration.utils.Constants
import com.mgmtp.a12.model.workflows.migration.utils.TestStreamSource
import io.kotest.matchers.iterator.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.apache.commons.io.IOUtils
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.CleanupMode
import org.junit.jupiter.api.io.TempDir
import org.xmlunit.assertj3.XmlAssert
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

private class BPMNMigratorBuilderTest {

    companion object {
        const val BPMN_MODEL = "ParallelGatewayProcess.bpmn"
        val BPMN_MODEL_PATH: Path = Paths.get(Constants.RESOURCE_PATH + BPMN_MODEL)
        val BPMN_MODEL_MIGRATED_PATH: Path =
            Paths.get(Constants.RESOURCE_PATH + "ParallelGatewayProcessMigrated.bpmn")
    }

    @Test
    fun `should migrate to version 9`(@TempDir(cleanup = CleanupMode.ALWAYS) tempDir: Path) {
        // given
        val migrator = BPMNMigratorBuilder("8.1.0", "9.0.0").build()
        val modelSource = TestStreamSource(BPMN_MODEL_PATH, tempDir.resolve(BPMN_MODEL) ?: Paths.get(""))

        // when
        val result: MigrationResult = migrator.migrate(modelSource)

        // then
        result.type shouldBe MigrationResultType.SUCCESSFUL
        result.errors.iterator().shouldBeEmpty()
        result.sourceModelVersion shouldBe "8.1.0"
        result.targetModelVersion shouldBe "9.0.0"

        val migratedModel = String(modelSource.getOutputStream(), StandardCharsets.UTF_8).trim { it <= ' ' }
        val expectedModel =
            IOUtils.toString(Files.newInputStream(BPMN_MODEL_MIGRATED_PATH), StandardCharsets.UTF_8).trim { it <= ' ' }
        XmlAssert.assertThat(migratedModel).and(expectedModel).areIdentical()
    }
}
