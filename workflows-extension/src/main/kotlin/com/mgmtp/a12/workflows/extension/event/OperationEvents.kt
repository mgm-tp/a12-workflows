/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.event

import com.fasterxml.jackson.databind.JsonNode
import com.mgmtp.a12.dataservices.document.DocumentReference
import org.springframework.context.ApplicationEvent

/**
 * Spring [ApplicationEvent] published before a task is assigned to a user.
 *
 * Listeners can veto or pre-process the assignment by handling this event.
 *
 * @property docRef reference to the document associated with the task
 * @property assignee the username that the task will be assigned to
 */
data class TaskBeforeAssignEvent(
    val docRef: DocumentReference,
    val assignee: String,
) : ApplicationEvent(docRef)

/**
 * Spring [ApplicationEvent] published after a task has been successfully assigned to a user.
 *
 * @property docRef reference to the document associated with the task
 * @property assignee the username the task was assigned to
 */
data class TaskAfterAssignEvent(
    val docRef: DocumentReference,
    val assignee: String,
) : ApplicationEvent(docRef)

/**
 * Spring [ApplicationEvent] published before a task is completed.
 *
 * Listeners can perform pre-completion validation or side effects by handling this event.
 *
 * @property docRef reference to the document associated with the task
 */
data class TaskBeforeCompleteEvent(
    val docRef: DocumentReference,
) : ApplicationEvent(docRef)

/**
 * Spring [ApplicationEvent] published after a task has been successfully completed.
 *
 * @property docRef reference to the document associated with the task
 */
data class TaskAfterCompleteEvent(
    val docRef: DocumentReference,
) : ApplicationEvent(docRef)

/**
 * Spring [ApplicationEvent] published before a BPMN process is started.
 *
 * Listeners can validate the request and veto the start by throwing an exception. The process
 * variables are converted before the event is published, so changes to [variables] do not reach
 * the started process.
 *
 * @property processDefinition the key of the BPMN process definition to start
 * @property businessKey the business key used to correlate the process instance
 * @property variables optional JSON payload of initial process variables
 */
data class ProcessBeforeStartEvent(
    val processDefinition: String,
    val businessKey: String,
    val variables: JsonNode?,
) : ApplicationEvent(businessKey)

/**
 * Spring [ApplicationEvent] published after a BPMN process has been successfully started.
 *
 * @property processDefinition the key of the BPMN process definition that was started
 * @property businessKey the business key used to correlate the process instance
 * @property variables optional JSON payload of initial process variables
 */
data class ProcessAfterStartEvent(
    val processDefinition: String,
    val businessKey: String,
    val variables: JsonNode?,
) : ApplicationEvent(businessKey)

/**
 * Spring [ApplicationEvent] published before a message is sent to a running BPMN process.
 *
 * Listeners can validate the message and veto sending it by throwing an exception. The payload
 * is converted before the event is published, so changes to [payload] do not reach the message.
 *
 * @property messageName the name of the BPMN message to send
 * @property businessKey the business key of the target process instance
 * @property processInstanceId optional additional correlation criterion next to [businessKey]
 * @property payload optional JSON payload attached to the message
 */
data class ProcessBeforeMessageSendEvent(
    val messageName: String,
    val businessKey: String,
    val processInstanceId: String?,
    val payload: JsonNode?,
) : ApplicationEvent(businessKey)

/**
 * Spring [ApplicationEvent] published after a message has been successfully sent to a BPMN process.
 *
 * @property messageName the name of the BPMN message that was sent
 * @property businessKey the business key of the target process instance
 * @property processInstanceId optional explicit process instance ID that was used
 * @property payload optional JSON payload that was attached to the message
 */
data class ProcessAfterMessageSendEvent(
    val messageName: String,
    val businessKey: String,
    val processInstanceId: String?,
    val payload: JsonNode?,
) : ApplicationEvent(businessKey)
