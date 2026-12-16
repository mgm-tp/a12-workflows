/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.bpmn.validation

import com.mgmtp.a12.model.workflows.migration.exception.MigrationException
import com.mgmtp.a12.model.workflows.migration.utils.Constants
import com.mgmtp.a12.model.workflows.migration.utils.FileSystemUtil
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.equals.shouldBeEqual
import org.jdom2.Document
import org.junit.jupiter.api.Test
import java.nio.file.Path
import java.nio.file.Paths

private class BPMNModelValidatorTest {

    companion object {
        var bpmnModelValidator: BPMNModelValidator = BPMNModelValidator()
        val BPMN_MODEL_PATH: Path = Paths.get(Constants.RESOURCE_PATH + "ParallelGatewayProcess.bpmn")
    }

    @Test
    fun `validate a valid BPMNModel`() {
        // given
        val document: Document = FileSystemUtil.getDocument(BPMN_MODEL_PATH)

        // when, then
        shouldNotThrowAny { bpmnModelValidator.validate(document, "8.0.0") }
    }

    @Test
    fun `should give an error because of an invalid model`() {
        // given
        val document: Document = FileSystemUtil.getDocument(BPMN_MODEL_PATH)

        // when, then
        val exception: Exception = shouldThrow<MigrationException> {
            bpmnModelValidator.validate(document, "9.0.0")
        }
        exception.message?.shouldBeEqual("The model is not a valid A12 bpmn model. Model Version 9.0.0 requires that formKey is set for every user task.")
    }
}
