/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.event.taskcreate

import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.cibseven.bpm.engine.delegate.DelegateTask
import org.springframework.context.event.EventListener

class TaskCreateListener(private val createMetadataHandler: CreateMetadataHandler) {

    @EventListener(condition = "#delegateTask.eventName.equals('create')")
    fun onTaskCreate(delegateTask: DelegateTask) {
        logger().info("TaskListener.onTaskCreate for task ${delegateTask.taskDefinitionKey} was triggered")
        createMetadataHandler.createDocumentMetadataByTask(delegateTask)
    }
}
