/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { vi } from "vitest";
import { legacy_createStore as createStore, applyMiddleware } from "redux";
import type { Middleware, UnknownAction } from "redux";

import { Activity, ActivityActions, ActivitySelectors } from "@com.mgmtp.a12.client/client-core";

import { WorkflowsActions } from "../../../actions/index.js";
import { closeCurrentFormAfterTaskCompleteMiddleware } from "../../../middlewares/internal/completeTask.closeCurrentFormMiddleware.js";
import { createActivity } from "../../testUtils/testUtils.js";
import { WorkflowsConstants } from "../../../utils/internal/constants.js";

import DataHolder = Activity.DataHolder;
import TASK_LIST_VIEW = WorkflowsConstants.TASK_LIST_VIEW;

type DataHolderDescriptor = Activity.DataHolderDescriptor;

const ACTIVITY_ID = "someActivityId";
const DOC_REF = "someDocRef";

const descriptor: DataHolderDescriptor = {
	view: TASK_LIST_VIEW,
	model: "someDocumentModel",
	instance: DOC_REF
};

const documentData = {
	id: "someId",
	modelId: "someDocumentModelId"
};

const dataHolder: DataHolder = {
	descriptor: descriptor,
	data: {
		document: documentData
	},
	datasourceActivityId: "someDatasourceActivityId",
	loadingState: "loading",
	savingState: "not_saved",
	dirty: false,
	busy: true,
	slices: {}
};

const taskFormActivity = createActivity({
	id: ACTIVITY_ID,
	descriptor: descriptor,
	dataHolders: [dataHolder],
	initiatingActivityId: "someInitialActivityId"
});

function getStore() {
	const capturedActions: UnknownAction[] = [];
	const captureMiddleware: Middleware = () => (next) => (action) => {
		capturedActions.push(action as UnknownAction);
		return next(action);
	};
	const initialState = { name: "getState" };
	const store = createStore(
		(state = initialState) => state,
		initialState,
		applyMiddleware(closeCurrentFormAfterTaskCompleteMiddleware, captureMiddleware)
	);
	return { dispatch: store.dispatch, getActions: () => capturedActions };
}

vi.spyOn(ActivitySelectors, "activities").mockReturnValue(() => {
	return { Activity: taskFormActivity };
});

describe("completeTask.closeCurrentFormMiddleware tests", () => {
	it("should successfully close current form after task completion", () => {
		// given
		const store = getStore();

		// when
		store.dispatch(
			WorkflowsActions.completeTask.done({
				params: {
					activityId: "someActivityId",
					document: documentData,
					docRef: DOC_REF
				},
				result: {}
			})
		);

		// then
		const actions = store.getActions();
		expect(actions).toHaveLength(2);
		expect(actions[0].type).toStrictEqual(ActivityActions.cancelRequested.type);
		expect(actions[1].type).toStrictEqual(WorkflowsActions.completeTask.done.type);
	});
});
