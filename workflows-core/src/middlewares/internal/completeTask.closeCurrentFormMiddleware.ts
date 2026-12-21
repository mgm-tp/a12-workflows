/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { Middleware } from "redux";

import {
	ActivityActions,
	ActivityMap,
	ActivitySelectors
} from "@com.mgmtp.a12.client/client-core/lib/core/activity/index.js";
import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging/index.js";

import { WorkflowsActions } from "../../actions/index.js";
import { WorkflowsConstants } from "../../utils/constants.js";

const logger = LoggerFactory.getLogger("completeTask.closeCurrentFormMiddleware");

export const closeCurrentFormAfterTaskCompleteMiddleware: Middleware = (api) => (next) => (action) => {
	if (WorkflowsActions.completeTask.done.match(action)) {
		logger.info(`Handling matched Workflows/COMPLETE_TASK action.`);
		logger.log(`Triggered by action: `, action);

		const taskFormDescriptor = {
			view: WorkflowsConstants.TASK_LIST_VIEW,
			instance: action.payload.params.docRef
		};
		logger.log(`Trying to find activities for task forms by descriptor`, taskFormDescriptor);
		// We only need to match the descriptor partially, ActivitySelectors.activityByDescriptor does deepEqual
		const taskFormActivities = ActivityMap.toList(ActivitySelectors.activities()(api.getState()))
			.filter((activity) => activity.descriptor.view == taskFormDescriptor.view)
			.filter((activity) => activity.descriptor.instance == taskFormDescriptor.instance);

		logger.log(`Found the following task form activities:`, taskFormActivities);

		const taskFormActivityIds = taskFormActivities.map((activity) => activity.id);

		logger.log(`Requesting cancelling of activities with ids ${taskFormActivityIds} to close task form`);
		api.dispatch(ActivityActions.cancelRequested({ activityIds: taskFormActivityIds }));
		logger.log(`Requested cancelling of activity with id ${taskFormActivityIds} to close task form`);
		logger.log("Finished handling Workflows/COMPLETE_TASK action");
		return next(action);
	}
	return next(action);
};
