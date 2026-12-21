/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.testFixtures.testUtils

import com.mgmtp.a12.dataservices.model.metadata.DocumentModelMetadataInjectorFactory
import com.mgmtp.a12.dataservices.model.metadata.internal.DocumentMetadataMetaModelProvider
import com.mgmtp.a12.dataservices.utils.internal.DocumentModelUtils

class TestDocumentMetadataMetaModelProvider(val documentModelUtils: DocumentModelUtils) : DocumentMetadataMetaModelProvider(documentModelUtils, null) {

    val documentMetadataPath = "/com/mgmtp/a12/platform/model/document-meta-data.json"

    override fun getModelName(): String = DocumentModelMetadataInjectorFactory.DOCUMENT_META_DATA_MODEL_NAME

    override fun getModelPath(): String = documentMetadataPath
}
