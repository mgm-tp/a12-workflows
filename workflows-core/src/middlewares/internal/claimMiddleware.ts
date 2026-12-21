/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { Middleware } from "redux";

import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging/index.js";
import { UaaSelectors } from "@com.mgmtp.a12.uaa/uaa-authentication-client/lib/index.js";

import { WorkflowsActions } from "../../actions/index.js";

const logger = LoggerFactory.getLogger("claimMiddleware");

/**
 * Maps any claim action to an assignTask action in order to assign the current user
 */
export const claimMiddleware: Middleware = (api) => (next) => (action) => {
	if (WorkflowsActions.claimRequested.match(action)) {
		logger.info("Handling matched Workflows/CLAIM_REQUESTED action");
		logger.log(`Triggered by action:`, action);

		const username = UaaSelectors.username(api.getState());
		if (!username) {
			throw Error("Could not extract username from UAA user found in the store.");
		}

		logger.log(`Found current username: ${username}`);

		api.dispatch(
			WorkflowsActions.assignTask.started({
				docRef: action.payload.docRef,
				assignee: username
			})
		);
		logger.log("Finished handling Workflows/CLAIM_REQUESTED action");
	}
	return next(action);
};
