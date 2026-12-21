/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { Dispatch, Middleware, MiddlewareAPI } from "redux";
import { AnyAction } from "typescript-fsa";

import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging/index.js";
import {
	ActivityActions,
	ActivityMap,
	ActivitySelectors
} from "@com.mgmtp.a12.client/client-core/lib/core/activity/index.js";
import { Logger } from "@com.mgmtp.a12.utils/utils-logging/api.js";

import { WorkflowsConstants } from "../../utils/constants.js";
import { WorkflowsActions } from "../../actions/index.js";

const reloadAfterCompleteTaskLogger = LoggerFactory.getLogger("reloadTaskOverviewAfterCompleteTaskMiddleware");
const reloadAfterAssignTaskLogger = LoggerFactory.getLogger("reloadTaskOverviewAfterAssignTaskMiddleware");
const reloadAfterSendMessageLogger = LoggerFactory.getLogger("reloadTaskOverviewAfterSendMessageMiddleware");
const reloadAfterStartProcessLogger = LoggerFactory.getLogger("reloadTaskOverviewAfterStartProcessMiddleware");

export const reloadTaskOverviewAfterCompleteTaskMiddleware: Middleware = (api) => (next) => (action) => {
	if (WorkflowsActions.completeTask.done.match(action)) {
		reloadAfterCompleteTaskLogger.info("Handling matched Workflows/COMPLETE_TASK_DONE action");
		reloadAfterCompleteTaskLogger.log(`Triggered by action: ${action}`);
		reloadData(api, reloadAfterCompleteTaskLogger);
		reloadAfterCompleteTaskLogger.log("Finished handling Workflows/COMPLETE_TASK_DONE action");
	}
	return next(action);
};

export const reloadTaskOverviewAfterAssignTaskMiddleware: Middleware = (api) => (next) => (action) => {
	if (WorkflowsActions.assignTask.done.match(action)) {
		reloadAfterAssignTaskLogger.info("Handling matched Workflows/ASSIGN_TASK_DONE action");
		reloadAfterAssignTaskLogger.log(`Triggered by action: ${action}`);
		reloadData(api, reloadAfterAssignTaskLogger);
		reloadAfterAssignTaskLogger.log("Finished handling Workflows/ASSIGN_TASK_DONE action");
	}
	return next(action);
};

export const reloadTaskOverviewAfterSendMessageMiddleware: Middleware = (api) => (next) => (action) => {
	if (WorkflowsActions.sendMessage.done.match(action)) {
		reloadAfterSendMessageLogger.info("Handling matched Workflows/SEND_MESSAGE_DONE action");
		reloadAfterSendMessageLogger.log(`Triggered by action: ${action}`);
		reloadData(api, reloadAfterSendMessageLogger);
		reloadAfterSendMessageLogger.log("Finished handling Workflows/SEND_MESSAGE_DONE action");
	}
	return next(action);
};

export const reloadTaskOverviewAfterStartProcessMiddleware: Middleware = (api) => (next) => (action) => {
	if (WorkflowsActions.startProcess.done.match(action)) {
		reloadAfterStartProcessLogger.info("Handling matched Workflows/START_PROCESS action");
		reloadAfterStartProcessLogger.log(`Triggered by action: ${action}`);
		reloadData(api, reloadAfterStartProcessLogger);
		reloadAfterStartProcessLogger.log("Finished handling Workflows/START_PROCESS action");
	}
	return next(action);
};

function reloadData(api: MiddlewareAPI<Dispatch<AnyAction>>, logger: Logger) {
	const matchingActivities = ActivityMap.toList(ActivitySelectors.activities()(api.getState()))
		.filter((activity) => WorkflowsConstants.TASK_LIST_VIEW === activity.descriptor.view)
		.filter((activity) => undefined === activity.descriptor.instance);

	logger.log(`Found the following candidate activities for current task overview:`, matchingActivities);

	if (matchingActivities.length !== 1) {
		logger.error(`Could not find unique activity representing the current task overview`);
	}
	const taskOverviewActivityId = matchingActivities[0].id;

	logger.log(`Requesting data reload of activity with id ${taskOverviewActivityId} to refresh task overview`);
	api.dispatch(ActivityActions.reloadData({ activityId: taskOverviewActivityId }));
	logger.log(`Requested data reload of activity with id ${taskOverviewActivityId} to refresh task overview`);
}
