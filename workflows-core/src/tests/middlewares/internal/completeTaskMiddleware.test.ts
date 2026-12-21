/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { Action } from "typescript-fsa";

import { FormEngineActions } from "@com.mgmtp.a12.formengine/formengine-core/lib/client-extensions/index.js";
import { Activity, ActivitySelectors } from "@com.mgmtp.a12.client/client-core/lib/core/activity/index.js";

import { completeTaskMiddleware } from "../../../middlewares/internal/completeTaskMiddleware.js";
import { createActivity, createEventButtonPayload, getStore } from "../../testUtils/testUtils.js";
import { WorkflowsEvents } from "../../../events/index.js";
import { WorkflowsActions } from "../../../actions/index.js";

import DataHolderDescriptor = Activity.DataHolderDescriptor;
import DataHolder = Activity.DataHolder;

let taskFormActivity: Activity;

const ACTIVITY_ID = "someCompleteTaskActivityId";
const DOC_REF = "someDocRef";

const MIDDLEWARES = [completeTaskMiddleware];
const INITIAL_STATE = { name: "getState" };

const completeTaskFromEngineEventAction = createEventButtonPayload(
	ACTIVITY_ID,
	WorkflowsEvents.COMPLETE_TASK,
	"form-engine/event/EVENT_BUTTON"
);

vi.spyOn(ActivitySelectors, "activityById").mockReturnValue(() => {
	return taskFormActivity;
});

const documentData = {
	id: "someId",
	modelId: "someModelId"
};

const descriptor: DataHolderDescriptor = {
	view: "someView",
	formModel: "someFormModel",
	taskId: "someTaskId",
	instance: DOC_REF
};

const expectedCompleteTaskAction = createCompleteTaskAction(documentData);

function createCompleteTaskAction(documentData: {
	id: string;
	modelId: string;
}): Action<WorkflowsActions.CompleteTaskPayload> {
	return WorkflowsActions.completeTask.started({
		activityId: ACTIVITY_ID,
		document: documentData,
		docRef: "someDocRef"
	});
}

describe("completeTaskMiddleware tests", () => {
	describe("regular DM", () => {
		it("should dispatch completeTaskAction", () => {
			// given
			const dataHolder: DataHolder = {
				descriptor: descriptor,
				data: {
					document: documentData
				},
				datasourceActivityId: "someDatasourceActivityId",
				loadingState: "loaded",
				savingState: "saved",
				dirty: false,
				busy: false,
				slices: {}
			};
			taskFormActivity = createActivity({
				id: ACTIVITY_ID,
				descriptor: descriptor,
				dataHolders: [dataHolder],
				initiatingActivityId: "someInitialActivityId"
			});
			const store = getStore(MIDDLEWARES, INITIAL_STATE);

			// when
			store.dispatch(FormEngineActions.event(completeTaskFromEngineEventAction));

			// then
			const actions = store.getActions();
			expect(actions).toHaveLength(2);
			expect(actions[0]).toStrictEqual(expectedCompleteTaskAction);
			expect(actions[1].type).toStrictEqual(FormEngineActions.event.type);
		});
	});
	describe("CDM", () => {
		it("should dispatch completeTaskAction", () => {
			const cddData = {
				cachedCdd: {
					cdd: documentData
				}
			};
			const dataHolder: DataHolder = {
				descriptor: descriptor,
				data: {
					cddState: cddData
				},
				datasourceActivityId: "someDatasourceActivityId",
				loadingState: "loaded",
				savingState: "saved",
				dirty: false,
				busy: false,
				slices: {}
			};
			taskFormActivity = createActivity({
				id: ACTIVITY_ID,
				descriptor: descriptor,
				dataHolders: [dataHolder],
				initiatingActivityId: "someInitialActivityId"
			});
			const store = getStore(MIDDLEWARES, INITIAL_STATE);

			// when
			store.dispatch(FormEngineActions.event(completeTaskFromEngineEventAction));

			// then
			const actions = store.getActions();
			expect(actions).toHaveLength(2);
			expect(actions[0]).toStrictEqual(expectedCompleteTaskAction);
			expect(actions[1].type).toStrictEqual(FormEngineActions.event.type);
		});
	});
});
