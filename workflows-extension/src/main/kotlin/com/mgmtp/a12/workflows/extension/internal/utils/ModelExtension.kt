/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.utils

import com.mgmtp.a12.dataservices.model.GenericModel
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import java.util.*

private const val MODEL_TYPE = "document"
private const val PURPOSE = "data binding"

fun GenericModel.getReferencedDocumentModelName(): String {
    val documentModelRef = this.header.modelReferences
        .filter { it.modelType.lowercase(Locale.getDefault()) == MODEL_TYPE }
        .first { it.purpose.lowercase(Locale.getDefault()) == PURPOSE }.reference

    if (documentModelRef == null) {
        logger().debug("Could not retrieve document model reference in form model ${this.header.id}.")
        return ""
    }

    logger().debug("Retrieved document model referenced in form model ${this.header.id}: $documentModelRef")
    return documentModelRef
}
