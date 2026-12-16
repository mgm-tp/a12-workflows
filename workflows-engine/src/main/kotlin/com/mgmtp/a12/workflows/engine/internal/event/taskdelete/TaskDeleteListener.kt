/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.event.taskdelete

import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.cibseven.bpm.engine.delegate.DelegateTask
import org.springframework.context.event.EventListener

class TaskDeleteListener(private val removeMetadataHandler: RemoveMetadataHandler) {

    @EventListener(condition = "#delegateTask.eventName.equals('delete')")
    fun onTaskDelete(delegateTask: DelegateTask) {
        logger().info("TaskListener.onTaskDelete for task ${delegateTask.taskDefinitionKey} was triggered")
        removeMetadataHandler.removeDocumentMetadataByTask(delegateTask)
    }
}
