/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { ActivityActions } from "@com.mgmtp.a12.client/client-core/lib/core/activity/index.js";

import { setInternalWorkflowsStateOnTaskFormMiddleware } from "../../../middlewares/internal/setInternalWorkflowsStateOnTaskFormMiddleware.js";
import { getStore } from "../../testUtils/testUtils.js";

const MIDDLEWARES = [setInternalWorkflowsStateOnTaskFormMiddleware];
const INITIAL_STATE = { name: "getState" };

describe(`setInternalWorkflowsStateOnTaskFormMiddleware tests`, () => {
	it(`should set WorkflowsInternalDocumentStatus correctly`, () => {
		const store = getStore(MIDDLEWARES, INITIAL_STATE);

		const action = ActivityActions.setData({
			activityId: "someActivityId",
			data: {
				document: {
					A12WF: {
						// workflowsInternalDocumentStatus is set correctly even if it isn't defined here as property
					}
				}
			}
		});

		store.dispatch(action);

		const actions = store.getActions();
		expect(actions).toHaveLength(1);
		expect(actions[0].type).toStrictEqual(ActivityActions.setData.type);
		expect(actions[0].payload.data.document.A12WF.WorkflowsInternalDocumentStatus).toStrictEqual("NON_EMPTY");
	});
	it(`should set WorkflowsInternalDocumentStatus correctly in nested a12wf metadata`, () => {
		const store = getStore(MIDDLEWARES, INITIAL_STATE);

		const action = ActivityActions.setData({
			activityId: "someActivityId",
			data: {
				document: {
					person: {
						name: "John",
						A12WF: {
							// workflowsInternalDocumentStatus is set correctly even if it isn't defined here as property
						}
					}
				}
			}
		});

		store.dispatch(action);

		const actions = store.getActions();
		expect(actions).toHaveLength(1);
		expect(actions[0].type).toStrictEqual(ActivityActions.setData.type);
		expect(actions[0].payload.data.document.person.A12WF.WorkflowsInternalDocumentStatus).toStrictEqual("NON_EMPTY");
	});
});
