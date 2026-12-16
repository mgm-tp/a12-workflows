/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

/**
 * String constants the Workflows middlewares, sagas and data loader use to identify the
 * task-list view and its flow.
 */
export namespace WorkflowsConstants {
	/** A12 view name identifying a task-list (task overview) activity. */
	export const TASK_LIST_VIEW = "TaskList";

	/**
	 * Name of the flow that receives the generated task form scenes if the application model contains one. Without
	 * such a flow, they are added to the flow containing the scene of the task list activity, but only for task forms
	 * that no scene of the application model shows yet.
	 */
	export const TASK_LIST_FLOW_NAME = "TaskFlow";
}
