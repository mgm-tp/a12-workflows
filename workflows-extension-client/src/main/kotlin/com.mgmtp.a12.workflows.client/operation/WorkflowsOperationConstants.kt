/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.client.operation

/**
 * Names of the Workflows RPC operations exposed by the Dataservices extension, and the operation
 * group they are registered under.
 *
 * The operation names are the JSON-RPC `method` values the A12 frontend sends.
 */
object WorkflowsOperationConstants {
    /** Operation name for completing a user task. */
    const val TASK_COMPLETE_OPERATION = "COMPLETE_TASK"

    /** Operation name for assigning a user task to a specific user. */
    const val TASK_ASSIGN_OPERATION = "ASSIGN_TASK"

    /** Operation name for starting a new BPMN process instance. */
    const val START_PROCESS_OPERATION = "START_PROCESS"

    /** Operation name for sending a BPMN message to a running process instance. */
    const val SEND_MESSAGE_OPERATION = "SEND_MESSAGE"

    /** Operation group every user-facing Workflows operation is registered under. */
    const val WORKFLOWS_OPERATIONS_GROUP = "A12_WORKFLOWS_OPERATIONS"
}
