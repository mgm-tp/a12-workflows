/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { Middleware } from "redux";

import { ActivityActions, ActivitySelectors } from "@com.mgmtp.a12.client/client-core/lib/core/activity/index.js";
import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging/index.js";

import { WorkflowsActions } from "../../actions/index.js";
import { isTaskOverview } from "../../utils/internal/common/index.js";
import { WorkflowsConstants } from "../../utils/constants.js";

const adaptAppModel = WorkflowsActions.adaptAppModel;

const logger = LoggerFactory.getLogger("adaptAppModelMiddleware");

/**
 * Redux middleware factory that adapts the application model whenever a task list
 * receives data.
 *
 * Intercepts every `Activity/SET_DATA` action of a task-list activity (activity
 * descriptor without an instance), including the ones of reloads, and dispatches a
 * {@link WorkflowsActions.adaptAppModel} action. The corresponding saga then adds
 * generated scenes for the task forms of the listed tasks to the application model.
 *
 * @param formComponentName - The name of the form component used to render task
 *   forms (e.g. `"FormEngine"`).
 * @returns A Redux `Middleware`.
 */
export const adaptAppModelMiddleware: (formComponentName: string) => Middleware =
	(formComponentName: string) => (api) => (next) => (action) => {
		if (ActivityActions.setData.match(action)) {
			logger.info(`Handling matched Activity/SET_DATA action.`);
			logger.log(`Triggered by action: ${action}`);
			const activity = ActivitySelectors.activityById(action.payload.activityId)(api.getState());

			if (activity === undefined) {
				throw Error("Could not find activity in redux store");
			}

			if (isTaskOverview(activity) && activity.descriptor.instance === undefined) {
				logger.info("Dispatching ADAPT_APP_MODEL action.");
				api.dispatch(
					adaptAppModel({
						activityId: action.payload.activityId,
						flowName: WorkflowsConstants.TASK_LIST_FLOW_NAME,
						formComponentName
					})
				);
			}
			logger.log("Finished handling Activity/SET_DATA action");
		}
		return next(action);
	};
