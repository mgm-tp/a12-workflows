/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.utils

import com.mgmtp.a12.model.workflows.migration.exception.MigrationException
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationError
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationErrorType
import com.mgmtp.a12.model.workflows.migration.utils.DefaultXmlTransformerCreator.create
import org.jdom2.Document
import org.jdom2.transform.JDOMSource
import java.io.OutputStream
import javax.xml.transform.TransformerException
import javax.xml.transform.stream.StreamResult

class DocumentSerializer {

    fun serializeDocumentToStream(out: OutputStream?, document: Document) {
        try {
            val transformer = create()
            val source = JDOMSource(document)
            transformer.transform(source, StreamResult(out))
        } catch (e: TransformerException) {
            throw MigrationException(
                MigrationError(
                    MigrationErrorType.SERIALIZATION_ERROR,
                    "-",
                    "Error transforming document with namespace '${document.getRootElement().namespace}'.",
                ),
            )
        }
    }
}
