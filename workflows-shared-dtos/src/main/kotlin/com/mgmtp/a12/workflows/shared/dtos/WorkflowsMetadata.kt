/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.shared.dtos

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.ASSIGNEE
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.BUSINESS_KEY
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.CREATION_DATE
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.DUE_DATE
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.FORM_KEY
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.ID
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.INITIATOR
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.KEY
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.NAME
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.PROCESS
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.PROCESS_DEFINITION
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.TASK
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.TASK_DEFINITION
import com.mgmtp.a12.workflows.shared.internal.constants.MetadataPropertyNames.WORKFLOWS_INTERNAL_DOCUMENT_STATUS

/**
 * Top-level metadata stored alongside a Workflows document.
 *
 * This structure is serialized into the document metadata and describes the BPMN process
 * context (definition, instance, and current task) in which the document participates.
 *
 * @property processDefinition static information about the BPMN process definition
 * @property taskDefinition static information about the current BPMN task definition
 * @property process runtime information about the running process instance
 * @property task runtime information about the current user task
 * @property workflowsInternalDocumentStatus deprecated; no longer used
 */
data class ProcessMetadata @JsonCreator constructor(
    @JsonProperty(PROCESS_DEFINITION)
    val processDefinition: ProcessDefinition,
    @JsonProperty(TASK_DEFINITION)
    val taskDefinition: TaskDefinition,
    @JsonProperty(PROCESS)
    val process: Process,
    @JsonProperty(TASK)
    val task: Task,
    @Deprecated("This property is not being used anymore and will be removed in the next June release.")
    @JsonProperty(WORKFLOWS_INTERNAL_DOCUMENT_STATUS)
    val workflowsInternalDocumentStatus: String = "",
)

/**
 * Static information about a deployed BPMN process definition.
 *
 * @property key the unique process definition key as specified in the BPMN model
 * @property name human-readable display name of the process definition
 */
data class ProcessDefinition(
    @JsonProperty(KEY)
    val key: String,
    @JsonProperty(NAME)
    val name: String,
)

/**
 * Static information about a BPMN user task definition.
 *
 * @property key the unique task definition key as specified in the BPMN model
 * @property name human-readable display name of the task
 * @property formKey optional key identifying the form to render for this task; `null` if none
 */
data class TaskDefinition(
    @JsonProperty(KEY)
    val key: String,
    @JsonProperty(NAME)
    val name: String,
    @JsonProperty(FORM_KEY)
    val formKey: String?,
)

/**
 * Runtime information about a running BPMN process instance.
 *
 * @property id the unique process instance ID assigned by the engine
 * @property businessKey the business key used to correlate the instance; `null` if not set
 * @property initiator username of the user who started the process; `null` if not tracked
 */
data class Process(
    @JsonProperty(ID)
    val id: String,
    @JsonProperty(BUSINESS_KEY)
    val businessKey: String?,
    @JsonProperty(INITIATOR)
    val initiator: String?,
)

/**
 * Runtime information about a BPMN user task.
 *
 * @property id the unique task instance ID assigned by the engine
 * @property creationDate ISO-8601 timestamp of when the task was created
 * @property dueDate deprecated; no longer used
 * @property assignee username of the user currently assigned to the task; `null` if unassigned
 */
data class Task(
    @JsonProperty(ID)
    val id: String,
    @JsonProperty(CREATION_DATE)
    val creationDate: String,
    @Deprecated("This property is not being used anymore and will be removed in the next June release.")
    @JsonProperty(DUE_DATE)
    val dueDate: String?,
    @JsonProperty(ASSIGNEE)
    val assignee: String?,
)
