/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { Middleware } from "redux";

import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging/index.js";
import { ActivityActions } from "@com.mgmtp.a12.client/client-core/lib/core/activity/index.js";

import { findA12wfObject } from "../../utils/internal/common/index.js";

const logger = LoggerFactory.getLogger("setInternalWorkflowsStateOnTaskFormMiddleware");

export const setInternalWorkflowsStateOnTaskFormMiddleware: Middleware = () => (next) => (action) => {
	if (ActivityActions.setData.match(action)) {
		try {
			const A12WF = findA12wfObject(action.payload.data) as { WorkflowsInternalDocumentStatus: string };
			A12WF.WorkflowsInternalDocumentStatus = "NON_EMPTY";
		} catch (error) {
			logger.log(`Ignoring because SET_DATA is not for a task form`);
		}
	}
	return next(action);
};
