/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.utils

import com.mgmtp.a12.workflows.extension.internal.testUtils.buildGenericModel
import com.mgmtp.a12.workflows.extension.testFixtures.TestResources.Names.DOCUMENT_MODEL_NAME_WITH_METADATA
import com.mgmtp.a12.workflows.shared.functions.testUtils.readResource
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

private class ModelExtensionTest {

    companion object {
        const val FORM_MODEL_NAME = "SimpleFillApplicant_FM"
        val formModelString = readResource<String>(this::class, "/models/formModels/$FORM_MODEL_NAME.json")
    }

    @Test
    fun `should get documentModelReference from form model as generic model`() {
        // given
        val genericModel = buildGenericModel(formModelString)

        // when
        val documentReference = genericModel.getReferencedDocumentModelName()

        // then
        documentReference shouldBe DOCUMENT_MODEL_NAME_WITH_METADATA
    }
}
