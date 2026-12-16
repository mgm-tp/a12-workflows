/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.event.taskcomplete

import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.cibseven.bpm.engine.delegate.DelegateTask
import org.springframework.context.event.EventListener

class TaskCompleteListener(private val taskCompleteHandler: TaskCompleteHandler) {

    @EventListener(condition = "#delegateTask.eventName.equals('complete')")
    fun onTaskComplete(delegateTask: DelegateTask) {
        logger().info("TaskCompleteListener.onTaskComplete for task ${delegateTask.taskDefinitionKey} was triggered.")
        taskCompleteHandler.removeDocumentMetadataByTask(delegateTask)
    }
}
