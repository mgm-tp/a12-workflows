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
	 * Name of the flow that receives the generated task form scenes. The application model must contain a flow with
	 * this name; without one, no task form scenes are generated.
	 */
	export const TASK_LIST_FLOW_NAME = "TaskFlow";
}
