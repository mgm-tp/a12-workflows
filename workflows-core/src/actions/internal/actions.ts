/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { actionCreatorFactory, type AnyAction } from "@com.mgmtp.a12.client/typescript-fsa-redux-5-compat";
import { Activity } from "@com.mgmtp.a12.client/client-core";

import type { DocumentDto } from "../../task/index.js";

const factory = actionCreatorFactory("Workflows");

/**
 * Namespace containing all Redux action creators and payload types for the
 * A12 Workflows client integration.
 *
 * Actions are created with `typescript-fsa`. Each async action has `.started`, `.done` and
 * `.failed` sub-actions: dispatch `.started`, the matching saga performs the JSON-RPC call and
 * dispatches `.done` or `.failed`. `.failed` carries a generic `Error`; the original cause is only
 * logged. `completeTask` ends without either when the document model is not loaded.
 *
 * @example
 * ```typescript
 * import { WorkflowsActions } from "@com.mgmtp.a12.workflows/workflows-core";
 *
 * // Dispatch to start a BPMN process
 * dispatch(WorkflowsActions.startProcess.started({ processDefinition: "myProcess", businessKey: "key-1" }));
 *
 * // Listen for the outcome
 * if (WorkflowsActions.isWorkflowsOutcomeAction(action)) { ... }
 * ```
 */
export namespace WorkflowsActions {
	/**
	 * Payload for the {@link assignTask} action.
	 */
	export interface AssignTaskPayload {
		/** The document reference identifying the task to assign. */
		docRef: string;
		/** The user ID or username to assign the task to. */
		assignee: string;
	}

	/** Assigns a workflow task to a user (handled by `assignTaskSaga`). */
	export const assignTask = factory.async<AssignTaskPayload, Record<string, never>, Error>("ASSIGN_TASK");

	/**
	 * Payload for the {@link completeTask} action.
	 */
	export interface CompleteTaskPayload {
		/** The ID of the activity whose task is being completed. */
		activityId: string;
		/**
		 * The task form's document. Only its `modelId` is used, to look up the document model; the data saved before
		 * the task is completed is the current data of the activity `activityId`.
		 */
		document: Activity.Data.Document;
		/** The document reference identifying the task to complete. */
		docRef: string;
	}

	/** Completes a workflow task with its form data and advances the process (handled by `completeTaskSaga`). */
	export const completeTask = factory.async<CompleteTaskPayload, Record<string, never>, Error>("COMPLETE_TASK");

	/**
	 * Payload for the {@link sendMessage} action.
	 */
	export interface SendMessagePayload {
		/** The name of the BPMN message or event to send. */
		eventName: string;
		/** The business key that identifies the target process instance. */
		businessKey: string;
		/** Optional process instance ID to narrow the target when multiple instances share the same business key. */
		processInstanceId?: string;
		/** Optional document payload to attach to the message. */
		payload?: DocumentDto;
	}

	/** Sends a BPMN message to a running process instance (handled by `sendMessageSaga`). */
	export const sendMessage = factory.async<SendMessagePayload, Record<string, never>, Error>("SEND_MESSAGE");

	/**
	 * Payload for the {@link startProcess} action.
	 */
	export interface StartProcessPayload {
		/** The key of the BPMN process definition to instantiate (not the process definition ID). */
		processDefinition: string;
		/** A domain-specific business key for the new process instance; the engine does not require it to be unique. */
		businessKey: string;
		/** Optional initial process variables to pass when starting the process. */
		variables?: DocumentDto;
	}

	/** Starts a new BPMN process instance (handled by `startProcessSaga`). */
	export const startProcess = factory.async<StartProcessPayload, Record<string, never>, Error>("START_PROCESS");

	/**
	 * Returns `true` if the given Redux action is any outcome action produced by
	 * the Workflows action creators (done, failed, or claim variants).
	 *
	 * Use this predicate in middleware or reducers to react generically to any
	 * completed or failed workflow operation without listing each action explicitly.
	 */
	export const isWorkflowsOutcomeAction = (action: AnyAction) => {
		return (
			startProcess.done.match(action) ||
			startProcess.failed.match(action) ||
			assignTask.done.match(action) ||
			assignTask.failed.match(action) ||
			completeTask.done.match(action) ||
			completeTask.failed.match(action) ||
			sendMessage.done.match(action) ||
			sendMessage.failed.match(action) ||
			claimRequested.match(action)
		);
	};

	/**
	 * Action creator for adding generated task form scenes to the application model whenever
	 * a task list activity receives data. Dispatched internally by `adaptAppModelMiddleware`.
	 */
	export const adaptAppModel = factory<AdaptAppModelPayload>("ADAPT_APP_MODEL");

	/**
	 * Payload for the {@link adaptAppModel} action.
	 */
	export interface AdaptAppModelPayload {
		readonly activityId: string;
		/**
		 * Name of the flow that receives the generated task form scenes. If the application model has no flow with
		 * this name, they are added to the flow containing the scene of the task list activity instead, but only for
		 * task forms that no scene of the application model shows yet.
		 */
		readonly flowName: string;
		readonly formComponentName: string;
	}

	/**
	 * Payload for the {@link claimRequested} action.
	 */
	export interface ClaimPayload {
		/** The document reference identifying the task to claim. */
		readonly docRef: string;
	}

	/** Synchronous action dispatched when the current user claims a workflow task. */
	export const claimRequested = factory<ClaimPayload>("CLAIM");
}
