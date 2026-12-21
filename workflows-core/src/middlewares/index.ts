/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { Middleware } from "redux";

import { adaptAppModelMiddleware } from "./internal/adaptAppModelMiddleware.js";
import { completeTaskMiddleware } from "./internal/completeTaskMiddleware.js";
import { addFormKeyToPushAction, addFormKeyToReplacementAction } from "./internal/addFormKeyToDescriptor.js";
import { claimMiddleware } from "./internal/claimMiddleware.js";
import {
	reloadTaskOverviewAfterAssignTaskMiddleware,
	reloadTaskOverviewAfterCompleteTaskMiddleware,
	reloadTaskOverviewAfterSendMessageMiddleware,
	reloadTaskOverviewAfterStartProcessMiddleware
} from "./internal/reloadTaskOverviewMiddleware.js";
import { sendMessageFromFormMiddleware } from "./internal/sendMessageFromFormMiddleware.js";
import { setInternalWorkflowsStateOnTaskFormMiddleware } from "./internal/setInternalWorkflowsStateOnTaskFormMiddleware.js";
import { closeCurrentFormAfterTaskCompleteMiddleware } from "./internal/completeTask.closeCurrentFormMiddleware.js";
import { taskOverviewActionsMiddleware } from "./internal/taskOverviewActionsMiddleware.js";

export { adaptAppModelMiddleware } from "./internal/adaptAppModelMiddleware.js";

/**
 * Configuration options for the Workflows middleware stack.
 */
export type WorkflowsMiddlewareOptions = {
	/**
	 * Name of the form component that renders task forms. `"FormEngine"` when the options
	 * object is omitted entirely.
	 */
	formComponentName: string;
};

/**
 * Flags that control which optional middlewares are included in the Workflows
 * middleware stack returned by {@link workflowsMiddlewares}.
 *
 * Each flag includes one middleware; all default to `true`. Pass a complete object,
 * partial objects are not merged with the defaults.
 */
export type WorkflowsMiddlewareInclusions = {
	/** Adds generated task form scenes to the application model whenever a task list receives data. */
	includeAdaptAppModelMiddleware: boolean;
	/** Adds the form key to push (navigate-to) descriptor actions. */
	includeAddFormKeyToPushAction: boolean;
	/** Adds the form key to replacement descriptor actions. */
	includeAddFormKeyToReplacementAction: boolean;
	/** Reloads the task overview after a task has been completed. */
	includeReloadTaskOverviewAfterCompleteTaskMiddleware: boolean;
	/** Reloads the task overview after a task has been assigned. */
	includeReloadTaskOverviewAfterAssignTaskMiddleware: boolean;
	/** Reloads the task overview after a BPMN message has been sent. */
	includeReloadTaskOverviewAfterSendMessageMiddleware: boolean;
	/** Reloads the task overview after a new BPMN process has been started. */
	includeReloadTaskOverviewAfterStartProcessMiddleware: boolean;
};

const defaultOptions: WorkflowsMiddlewareOptions = { formComponentName: "FormEngine" };
const defaultMiddlewareOptions: WorkflowsMiddlewareInclusions = {
	includeAdaptAppModelMiddleware: true,
	includeAddFormKeyToPushAction: true,
	includeAddFormKeyToReplacementAction: true,
	includeReloadTaskOverviewAfterCompleteTaskMiddleware: true,
	includeReloadTaskOverviewAfterAssignTaskMiddleware: true,
	includeReloadTaskOverviewAfterSendMessageMiddleware: true,
	includeReloadTaskOverviewAfterStartProcessMiddleware: true
};

/**
 * Builds the ordered list of Redux middlewares for the A12 Workflows integration.
 *
 * The core middlewares (complete task, claim, send message, task overview actions, etc.) are
 * always included; {@link WorkflowsMiddlewareInclusions} toggles the optional ones. Backs
 * {@link WorkflowsFactories.createMiddlewares} and
 * {@link WorkflowsFactories.createMiddlewaresFromOptions}.
 *
 * @param options - Defaults to `{ formComponentName: "FormEngine" }`.
 * @param middlewareOptions - Defaults to every flag `true`.
 */
export function workflowsMiddlewares(
	options: WorkflowsMiddlewareOptions = defaultOptions,
	middlewareOptions: WorkflowsMiddlewareInclusions = defaultMiddlewareOptions
): Middleware[] {
	const middlewares: Middleware[] = [
		completeTaskMiddleware,
		closeCurrentFormAfterTaskCompleteMiddleware,
		claimMiddleware,
		sendMessageFromFormMiddleware,
		setInternalWorkflowsStateOnTaskFormMiddleware,
		taskOverviewActionsMiddleware
	];
	if (middlewareOptions.includeAdaptAppModelMiddleware) {
		middlewares.push(adaptAppModelMiddleware(options.formComponentName));
	}
	if (middlewareOptions.includeAddFormKeyToPushAction) {
		middlewares.push(addFormKeyToPushAction);
	}
	if (middlewareOptions.includeAddFormKeyToReplacementAction) {
		middlewares.push(addFormKeyToReplacementAction);
	}
	if (middlewareOptions.includeReloadTaskOverviewAfterCompleteTaskMiddleware) {
		middlewares.push(reloadTaskOverviewAfterCompleteTaskMiddleware);
	}
	if (middlewareOptions.includeReloadTaskOverviewAfterAssignTaskMiddleware) {
		middlewares.push(reloadTaskOverviewAfterAssignTaskMiddleware);
	}
	if (middlewareOptions.includeReloadTaskOverviewAfterSendMessageMiddleware) {
		middlewares.push(reloadTaskOverviewAfterSendMessageMiddleware);
	}
	if (middlewareOptions.includeReloadTaskOverviewAfterStartProcessMiddleware) {
		middlewares.push(reloadTaskOverviewAfterStartProcessMiddleware);
	}
	return middlewares;
}
