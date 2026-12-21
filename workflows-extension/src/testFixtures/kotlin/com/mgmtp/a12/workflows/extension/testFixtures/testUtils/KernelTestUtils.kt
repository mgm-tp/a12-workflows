/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.testFixtures.testUtils

import com.mgmtp.a12.kernel.md.document.api.services.DocumentDeserializationConfig
import com.mgmtp.a12.kernel.md.document.api.services.DocumentSerializationConfig
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2
import com.mgmtp.a12.kernel.md.facade.DocumentModelServiceFactory
import com.mgmtp.a12.kernel.md.facade.DocumentServiceFactory
import com.mgmtp.a12.kernel.md.model.api.IDocumentModel
import com.mgmtp.a12.kernel.md.model.api.services.IDocumentModelResolver
import com.mgmtp.a12.model.notification.RankedNotification
import java.io.StringReader

fun deserializeDocumentV2(documentString: String, documentModelString: String, documentModelName: String): DocumentV2 {
    val documentModelSerializer = DocumentModelServiceFactory().createDocumentModelSerializer()
    val documentModelResolver = object : IDocumentModelResolver {
        override fun getDocumentModelById(id: String): IDocumentModel = documentModelSerializer.deserialize(documentModelString.reader())
    }
    val documentSerializer = DocumentServiceFactory(documentModelResolver).createDocumentV2Serializer()
    val jsonDeserializationConfig: DocumentDeserializationConfig = DocumentDeserializationConfig
        .builder()
        .format(DocumentSerializationConfig.Format.JSON)
        .build()
    return documentSerializer.deserializeV2(
        documentString.reader(),
        documentModelName,
        jsonDeserializationConfig,
    ) { n: RankedNotification ->
        println(n)
    }
}

fun deserializeDocumentModel(documentModelString: String): IDocumentModel = DocumentModelServiceFactory().createDocumentModelSerializer().deserialize(StringReader(documentModelString))
