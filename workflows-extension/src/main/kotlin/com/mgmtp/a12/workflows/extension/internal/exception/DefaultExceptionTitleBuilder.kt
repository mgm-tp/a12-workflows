/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.exception

import com.mgmtp.a12.workflows.extension.exception.WorkflowsRpcExceptionKeys.ASSIGN_TASK_HTTP_CLIENT_EXCEPTION
import com.mgmtp.a12.workflows.extension.exception.WorkflowsRpcExceptionKeys.COMPLETE_TASK_HTTP_CLIENT_EXCEPTION
import com.mgmtp.a12.workflows.extension.exception.WorkflowsRpcExceptionKeys.SEND_MESSAGE_HTTP_CLIENT_EXCEPTION
import com.mgmtp.a12.workflows.extension.exception.WorkflowsRpcExceptionKeys.START_PROCESS_HTTP_CLIENT_EXCEPTION

fun buildTitle(errorPrefix: String, exceptionKey: String): String {
    val defaultErrorTitle = "during process execution"
    val templateString = "$defaultErrorTitle after %s operation"

    val suffix = when (exceptionKey) {
        ASSIGN_TASK_HTTP_CLIENT_EXCEPTION -> String.format(templateString, "ASSIGN_TASK")
        COMPLETE_TASK_HTTP_CLIENT_EXCEPTION -> String.format(templateString, "COMPLETE_TASK")
        START_PROCESS_HTTP_CLIENT_EXCEPTION -> String.format(templateString, "START_PROCESS")
        SEND_MESSAGE_HTTP_CLIENT_EXCEPTION -> String.format(templateString, "SEND_MESSAGE")
        else -> defaultErrorTitle
    }

    return "$errorPrefix $suffix"
}
