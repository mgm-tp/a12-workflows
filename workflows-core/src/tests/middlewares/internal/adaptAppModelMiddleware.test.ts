/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { vi } from "vitest";
import { legacy_createStore as createStore, applyMiddleware } from "redux";
import type { Middleware, UnknownAction } from "redux";

import { Activity, ActivityActions, ActivitySelectors } from "@com.mgmtp.a12.client/client-core";

import { adaptAppModelMiddleware } from "../../../middlewares/index.js";
import { createActivity } from "../../testUtils/testUtils.js";
import { WorkflowsActions } from "../../../actions/index.js";
import { WorkflowsConstants } from "../../../utils/internal/constants.js";

type DataHolderDescriptor = Activity.DataHolderDescriptor;
import DataHolder = Activity.DataHolder;
import TASK_LIST_VIEW = WorkflowsConstants.TASK_LIST_VIEW;

const ACTIVITY_ID = "someActivityId";

const descriptor: DataHolderDescriptor = {
	view: TASK_LIST_VIEW,
	model: "someDocumentModel"
};

const documentData = {
	id: "someId",
	modelId: "someDocumentModelId"
};

const dataHolder: DataHolder = {
	descriptor: descriptor,
	data: {
		documents: [documentData]
	},
	datasourceActivityId: "someDatasourceActivityId",
	loadingState: "loading",
	savingState: "not_saved",
	dirty: false,
	busy: true,
	slices: {}
};

const taskOverviewActivity = createActivity({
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
		applyMiddleware(adaptAppModelMiddleware("FormEngine"), captureMiddleware)
	);
	return { dispatch: store.dispatch, getActions: () => capturedActions };
}

vi.spyOn(ActivitySelectors, "activityById").mockReturnValue(() => {
	return taskOverviewActivity;
});

describe("adaptAppModelMiddleware tests", () => {
	it("should successfully dispatch ADAPT_APP_MODEL action", () => {
		// given
		const store = getStore();
		const action = ActivityActions.setData({
			activityId: "someActivityId",
			data: {
				documents: [
					{
						documentData
					}
				]
			}
		});

		// when
		store.dispatch(action);

		// then
		const actions = store.getActions();
		expect(actions).toHaveLength(2);
		expect(actions[0].type).toStrictEqual(WorkflowsActions.adaptAppModel.type);
		expect(actions[0].payload).toStrictEqual({
			activityId: ACTIVITY_ID,
			flowName: WorkflowsConstants.TASK_LIST_FLOW_NAME,
			formComponentName: "FormEngine"
		});
		expect(actions[1].type).toStrictEqual(ActivityActions.setData.type);
	});
});
