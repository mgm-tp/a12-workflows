/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.utils

import com.mgmtp.a12.kernel.md.document.apiV2.DocumentPointer
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.GroupInstanceV2
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.utils.IDocumentV2Visitor
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.utils.IDocumentV2Visitor.DescendType
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.A12WF

fun DocumentV2.getDocumentPointerToA12wfMetadata(): DocumentPointer? {
    var a12wfPointer: DocumentPointer? = null
    this.traverse(object : IDocumentV2Visitor {
        override fun visitGroup(
            pointerRelativeToBase: DocumentPointer,
            group: GroupInstanceV2,
        ): DescendType = if (pointerRelativeToBase.fullName().contains(A12WF)) {
            a12wfPointer = pointerRelativeToBase
            DescendType.SKIP_CHILDREN
        } else {
            DescendType.VISIT_CHILDREN
        }
    })
    return a12wfPointer
}

fun DocumentV2.getTextValueFromA12wfMetadata(relativePath: String): String? {
    val a12wfPointer = this.getDocumentPointerToA12wfMetadata()
    if (a12wfPointer == null) {
        return null
    }
    val pointerToMetadataField = DocumentPointer.of(a12wfPointer.toString() + relativePath)
    return this.fieldValue(pointerToMetadataField) as String?
}
