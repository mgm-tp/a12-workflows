/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.exception.constants

object WorkflowsExceptionTitleBase {
    const val START_PROCESS_ERROR_TITLE = "Could not start process instance"
    const val TASK_ASSIGN_ERROR_TITLE = "Could not assign task"
    const val TASK_COMPLETE_ERROR_TITLE = "Could not complete task"
    const val SEND_MESSAGE_ERROR_TITLE = "Could not send message"

    const val CREATE_DOCUMENT_ERROR_TITLE = "Could not create document"
    const val CREATE_METADATA_ERROR_TITLE = "Could not create metadata"
    const val REMOVE_METADATA_ERROR_TITLE = "Could not remove metadata"
    const val GET_PROCESS_VARIABLE_UPDATES_ERROR_TITLE = "Could not get annotated fields"
    const val SET_STATUS_ERROR_TITLE = "Could not update document"

    const val PROCESS_ENGINE_ERROR_TITLE = "Could not access CIB 7"
}
