/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.sync

import com.mgmtp.a12.dataservices.document.events.DocumentAfterUpdateEvent
import com.mgmtp.a12.kernel.md.document.apiV2.DocumentPointer
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.GroupInstanceV2
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.utils.IDocumentV2Visitor
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.utils.IDocumentV2Visitor.DescendType
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.A12WF
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.ID
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.TASK
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.springframework.context.event.EventListener

class SynchronizationListeners(
    private val synchronizationHandler: SynchronizationHandler,
) {

    @EventListener
    fun onModifyDocument(event: DocumentAfterUpdateEvent) {
        val oldDocument = event.oldDocument.kernelDocument
        val newDocument = event.newDocument.kernelDocument
        logger().info("Handling ${event::class.simpleName}")

        val oldTaskId: String? = getTaskId(oldDocument)
        val newTaskId: String? = getTaskId(newDocument)

        // Bugfix for A12WF-1380/81
        // no sync on metadata removal or creation
        if ((oldTaskId != null && newTaskId != null) && oldTaskId == newTaskId) {
            synchronizationHandler.propagateValues(event.newDocument, newTaskId)
        }
        logger().debug("Finished handling ${event::class.simpleName}.")
    }

    private fun getTaskId(document: DocumentV2): String? {
        var taskId: String? = null
        document.traverse(object : IDocumentV2Visitor {
            override fun visitGroup(
                pointerRelativeToBase: DocumentPointer,
                group: GroupInstanceV2,
            ): DescendType = if (pointerRelativeToBase.fullName().contains(A12WF)) {
                taskId = group.group(TASK)?.field(ID)?.value() as String?
                DescendType.SKIP_CHILDREN
            } else {
                DescendType.VISIT_CHILDREN
            }
        })
        return taskId
    }
}
