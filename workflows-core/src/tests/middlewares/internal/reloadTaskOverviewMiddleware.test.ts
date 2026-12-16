/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { vi } from "vitest";

import { ActivityActions, ActivitySelectors } from "@com.mgmtp.a12.client/client-core";

import {
	reloadTaskOverviewAfterAssignTaskMiddleware,
	reloadTaskOverviewAfterCompleteTaskMiddleware,
	reloadTaskOverviewAfterSendMessageMiddleware,
	reloadTaskOverviewAfterStartProcessMiddleware
} from "../../../middlewares/internal/reloadTaskOverviewMiddleware.js";
import { createActivity, getStore } from "../../testUtils/testUtils.js";
import { WorkflowsConstants } from "../../../utils/internal/constants.js";
import { WorkflowsActions } from "../../../actions/index.js";

const ACTIVITY_ID = "someOverviewActivityId";

const MIDDLEWARES = [
	reloadTaskOverviewAfterCompleteTaskMiddleware,
	// reloadTaskOverviewAfterAssignTaskMiddleware is disabled by purpose for a test case
	// reloadTaskOverviewAfterAssignTaskMiddleware,
	reloadTaskOverviewAfterSendMessageMiddleware,
	reloadTaskOverviewAfterStartProcessMiddleware
];
const INITIAL_STATE = { name: "getState" };

const appOverviewActivity = createActivity({
	id: ACTIVITY_ID,
	descriptor: {
		view: WorkflowsConstants.TASK_LIST_VIEW,
		instance: undefined
	},
	initiatingActivityId: "someInitialActivityId",
	activityDataHolder: {}
});

vi.spyOn(ActivitySelectors, "activities").mockReturnValue(() => {
	return { Activity: appOverviewActivity };
});

describe(`reloadTaskOverviewMiddleware tests`, () => {
	describe(`reloadTaskOverviewAfterCompleteTaskMiddleware tests`, () => {
		it(`should dispatch RELOAD action if Task has been completed`, () => {
			const store = getStore(MIDDLEWARES, INITIAL_STATE);

			store.dispatch(
				WorkflowsActions.completeTask.done({
					params: {
						activityId: "someActivityId",
						document: {
							id: "someDocId",
							modelId: "someModelId"
						},
						docRef: "someDocRef"
					},
					result: {}
				})
			);

			const actions = store.getActions();
			expect(actions).toHaveLength(2);
			expect(actions[0].type).toStrictEqual(ActivityActions.reloadData.type);
			expect(actions[1].type).toStrictEqual(WorkflowsActions.completeTask.done.type);
		});
		it("should not dispatch RELOAD action if completing Task has failed", () => {
			const store = getStore(MIDDLEWARES, INITIAL_STATE);

			store.dispatch(
				WorkflowsActions.completeTask.failed({
					params: {
						activityId: "someActivityId",
						document: {
							id: "someDocId",
							modelId: "someModelId"
						},
						docRef: "someDocRef"
					},
					error: new Error("someErrorMessage")
				})
			);

			const actions = store.getActions();
			expect(actions).toHaveLength(1);
			expect(actions[0].type).toStrictEqual(WorkflowsActions.completeTask.failed.type);
		});
	});
	describe(`reloadTaskOverviewAfterAssignTaskMiddleware tests`, () => {
		it(`should dispatch RELOAD action if Task has been assigned`, () => {
			const store = getStore([reloadTaskOverviewAfterAssignTaskMiddleware], INITIAL_STATE);

			store.dispatch(
				WorkflowsActions.assignTask.done({
					params: {
						docRef: "someDocRef",
						assignee: "someAssignee"
					},
					result: {}
				})
			);

			const actions = store.getActions();
			expect(actions).toHaveLength(2);
			expect(actions[0].type).toStrictEqual(ActivityActions.reloadData.type);
			expect(actions[1].type).toStrictEqual(WorkflowsActions.assignTask.done.type);
		});
		it("should not dispatch RELOAD action if Assign Task action has been invoked but reloadTaskOverviewAfterAssignTaskMiddleware is not included", () => {
			const store = getStore(MIDDLEWARES, INITIAL_STATE);

			store.dispatch(
				WorkflowsActions.assignTask.done({
					params: {
						docRef: "someDocRef",
						assignee: "someAssignee"
					},
					result: {}
				})
			);

			const actions = store.getActions();
			expect(actions).toHaveLength(1);
			expect(actions[0].type).toStrictEqual(WorkflowsActions.assignTask.done.type);
		});
	});
	describe("reloadTaskOverviewAfterSendMessageMiddleware tests", () => {
		it(`should dispatch RELOAD action if message has been sent`, () => {
			const store = getStore(MIDDLEWARES, INITIAL_STATE);

			store.dispatch(
				WorkflowsActions.sendMessage.done({
					params: {
						eventName: "someEventName",
						businessKey: "someBusinessKey",
						processInstanceId: "someProcessInstanceId",
						payload: {
							id: "someDocId",
							modelId: "someModelId"
						}
					},
					result: {}
				})
			);

			const actions = store.getActions();
			expect(actions).toHaveLength(2);
			expect(actions[0].type).toStrictEqual(ActivityActions.reloadData.type);
			expect(actions[1].type).toStrictEqual(WorkflowsActions.sendMessage.done.type);
		});
	});
	describe("reloadTaskOverviewAfterStartProcessMiddleware tests", () => {
		it(`should dispatch RELOAD action if process has been started`, () => {
			const store = getStore(MIDDLEWARES, INITIAL_STATE);

			store.dispatch(
				WorkflowsActions.startProcess.done({
					params: {
						processDefinition: "someProcessDefinition",
						businessKey: "someBusinessKey",
						variables: {}
					},
					result: {}
				})
			);

			const actions = store.getActions();
			expect(actions).toHaveLength(2);
			expect(actions[0].type).toStrictEqual(ActivityActions.reloadData.type);
			expect(actions[1].type).toStrictEqual(WorkflowsActions.startProcess.done.type);
		});
	});
});
