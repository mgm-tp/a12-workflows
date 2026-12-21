/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

/**
 * Namespace containing event name constants used by the A12 Workflows integration.
 *
 * These string constants represent the A12 client event names that trigger the
 * corresponding Workflows operations. The Workflows middlewares match `START_PROCESS`,
 * `CLAIM`, `COMPLETE_TASK` and `SEND_MESSAGE` to bridge the event-driven A12 client
 * model with Redux actions; `ASSIGN_TASK` is not matched by any of them.
 *
 * @example
 * ```typescript
 * import { WorkflowsEvents } from "@com.mgmtp.a12.workflows/workflows-core";
 *
 * // Check whether an A12 client event is a workflow action:
 * if (event.name === WorkflowsEvents.COMPLETE_TASK) { ... }
 * ```
 */
export namespace WorkflowsEvents {
	/**
	 * Prefix of a task overview event button that starts a new BPMN process instance.
	 *
	 * The event must be named `startProcess_<processDefinitionKey>[_<subtype>]`. The optional subtype is passed
	 * as the process variable `subtype`, and the business key is a random UUID. A bare `"startProcess"` starts
	 * nothing and only logs an error.
	 */
	export const START_PROCESS = "startProcess";
	/** Task overview row action that claims the task of that row for the logged-in user. */
	export const CLAIM = "claim";
	/**
	 * Event name that triggers completing the current task and advancing the process.
	 * Named `"proceed"` in the A12 client event model.
	 */
	export const COMPLETE_TASK = "proceed";
	/** Event name that triggers sending a BPMN message to a running process instance. */
	export const SEND_MESSAGE = "sendMessage";
	/**
	 * Reserved event name for assigning a task. No built-in middleware handles it, so an event with this name has
	 * no effect; assign tasks by dispatching `WorkflowsActions.assignTask.started` or through {@link CLAIM}.
	 */
	export const ASSIGN_TASK = "assignTask";
}
