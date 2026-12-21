/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.exception

/**
 * Message keys used to identify the type of error in a [WorkflowsRpcException].
 *
 * These keys are intended for client-side error handling and localisation. Each key corresponds
 * to a specific failure scenario that can occur during a Workflows operation.
 */
object WorkflowsRpcExceptionKeys {
    const val START_PROCESS_HTTP_CLIENT_EXCEPTION = "error.workflows.start.process.http.client.exception"
    const val TASK_DOCUMENT_NOT_FOUND_EXCEPTION = "error.workflows.task.document.notFound"
    const val TASK_METADATA_NOT_FOUND_EXCEPTION = "error.workflows.task.metadata.notFound"
    const val SEND_MESSAGE_HTTP_CLIENT_EXCEPTION = "error.workflows.send.message.http.client.exception"
    const val ASSIGN_TASK_HTTP_CLIENT_EXCEPTION = "error.workflows.assign.task.http.client.exception"
    const val COMPLETE_TASK_HTTP_CLIENT_EXCEPTION = "error.workflows.complete.task.http.client.exception"
    const val METADATA_FIELD_NOT_FOUND_EXCEPTION = "error.workflows.task.metadataField.notFound"
    const val PROCESS_ENGINE_ACCESS_EXCEPTION = "error.workflows.process.engine.access.exception"
}
