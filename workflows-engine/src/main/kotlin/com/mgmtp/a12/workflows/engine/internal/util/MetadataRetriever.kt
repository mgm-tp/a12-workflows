/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.util

import com.fasterxml.jackson.databind.ObjectMapper
import com.mgmtp.a12.workflows.shared.dtos.Process
import com.mgmtp.a12.workflows.shared.dtos.ProcessDefinition
import com.mgmtp.a12.workflows.shared.dtos.ProcessMetadata
import com.mgmtp.a12.workflows.shared.dtos.Task
import com.mgmtp.a12.workflows.shared.dtos.TaskDefinition
import org.cibseven.bpm.engine.RepositoryService
import org.cibseven.bpm.engine.RuntimeService
import org.cibseven.bpm.engine.delegate.DelegateTask
import org.cibseven.bpm.engine.impl.persistence.entity.TaskEntity
import org.cibseven.bpm.model.bpmn.impl.BpmnModelConstants
import org.springframework.stereotype.Component
import java.util.*
import org.cibseven.bpm.model.bpmn.instance.Task as BpmnTask

@Component
class MetadataRetriever(
    val repositoryService: RepositoryService,
    val runtimeService: RuntimeService,
    val objectMapper: ObjectMapper,
) {

    private data class ProcessLevelMetadata(val processDefinition: ProcessDefinition, val process: Process)
    private data class TaskLevelMetadata(val taskDefinition: TaskDefinition, val task: Task)

    fun retrieveMetadata(delegateTask: DelegateTask): ProcessMetadata {
        val execution = delegateTask.execution
        val (processDefinition, process) = retrieveProcessLevelMetadata(
            execution.id,
            execution.processDefinitionId,
            execution.processInstanceId,
            execution.businessKey,
        )
        val (taskDefinition, task) = retrieveTaskLevelMetadata(delegateTask)

        return ProcessMetadata(processDefinition, taskDefinition, process, task)
    }

    private fun retrieveProcessLevelMetadata(
        executionId: String,
        processDefinitionId: String,
        processInstanceId: String,
        businessKey: String?,
    ): ProcessLevelMetadata {
        val processEngineProcessDefinition = repositoryService.getProcessDefinition(processDefinitionId)
        val processDefinition = ProcessDefinition(
            processEngineProcessDefinition.key,
            processEngineProcessDefinition.name ?: processEngineProcessDefinition.key,
        )
        val initiatorVariable = runtimeService.getVariable(executionId, "initiator") as String?
        val process = Process(
            processInstanceId,
            businessKey?.ifEmpty { null },
            initiatorVariable?.ifEmpty { null },
        )

        return ProcessLevelMetadata(processDefinition, process)
    }

    private fun retrieveTaskLevelMetadata(delegateTask: DelegateTask): TaskLevelMetadata {
        val formKey = getTaskFormKey(delegateTask, delegateTask.processDefinitionId, delegateTask.taskDefinitionKey)
        val taskDefinition =
            TaskDefinition(delegateTask.taskDefinitionKey, delegateTask.name, formKey)
        val task = createTask(delegateTask.id, delegateTask.createTime, delegateTask.dueDate, delegateTask.assignee)

        return TaskLevelMetadata(taskDefinition, task)
    }

    private fun getTaskFormKey(taskEntity: Any, processDefinitionId: String, taskDefinitionKey: String): String = if (taskEntity is TaskEntity) {
        getInitializedFormKey(taskEntity)
    } else {
        getTaskFormKeyFromModel(processDefinitionId, taskDefinitionKey)
    } ?: taskDefinitionKey

    private fun getInitializedFormKey(taskEntity: TaskEntity) = try {
        taskEntity.formKey
    } catch (e: Exception) {
        taskEntity.initializeFormKey()
        taskEntity.formKey
    }

    private fun getTaskFormKeyFromModel(processDefinitionId: String, taskDefinitionKey: String): String {
        val taskModel = repositoryService.getBpmnModelInstance(processDefinitionId)
        val taskModelElement = taskModel.getModelElementById<BpmnTask>(taskDefinitionKey)
        return taskModelElement.getAttributeValueNs(BpmnModelConstants.CAMUNDA_NS, "formKey")
    }

    private fun createTask(taskId: String, createTime: Date, dueTime: Date?, assignee: String?): Task {
        val creationDate = objectMapper.dateFormat.format(createTime)
        val dueDate = formatDateOrEmpty(dueTime)

        return Task(taskId, creationDate, dueDate, assignee)
    }

    private fun formatDateOrEmpty(date: Date?): String? = when (date) {
        null -> null
        else -> objectMapper.dateFormat.format(date)
    }
}
