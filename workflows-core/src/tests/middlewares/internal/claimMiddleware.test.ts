/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { AuthenticationState, AuthenticationType } from "@com.mgmtp.a12.uaa/uaa-authentication-client/lib/index.js";
import { UaaLoggedInSlice } from "@com.mgmtp.a12.uaa/uaa-authentication-client/lib/internal/selectors.js";

import { claimMiddleware } from "../../../middlewares/internal/claimMiddleware.js";
import { WorkflowsActions } from "../../../actions/index.js";
import { getStore } from "../../testUtils/testUtils.js";

const MIDDLEWARES = [claimMiddleware];
const username = "someUserName";

const INITIAL_STATE_WITH_UNDEFINED_USER = {
	name: "getState"
};

const INITIAL_STATE_WITH_EMPTY_USERNAME = {
	name: "getState",
	uaa: {
		user: {
			username: "",
			displayName: ""
		},
		state: AuthenticationState.AUTHENTICATED,
		authenticationType: AuthenticationType.LOCAL
	} satisfies UaaLoggedInSlice
};

const INITIAL_STATE_WITH_UAA_SLICE = {
	name: "getState",
	uaa: {
		user: {
			username: username,
			displayName: username
		},
		state: AuthenticationState.AUTHENTICATED,
		authenticationType: AuthenticationType.LOCAL
	} satisfies UaaLoggedInSlice
};

const claimRequestAction = WorkflowsActions.claimRequested({ docRef: "someDocRef" });

describe(`claimMiddleware tests`, () => {
	it(`should dispatch ASSIGN_TASK action`, () => {
		const store = getStore(MIDDLEWARES, INITIAL_STATE_WITH_UAA_SLICE);

		store.dispatch(claimRequestAction);

		const actions = store.getActions();
		expect(actions).toHaveLength(2);
		expect(actions[0].type).toStrictEqual(WorkflowsActions.assignTask.started.type);
		expect(actions[1].type).toStrictEqual(WorkflowsActions.claimRequested.type);
	});
	it.each([
		[undefined, INITIAL_STATE_WITH_UNDEFINED_USER],
		["an empty string", INITIAL_STATE_WITH_EMPTY_USERNAME]
	])(
		`should not dispatch ASSIGN_TASK action if username is %s`,
		(printedValueForUserName: string | undefined, INITIAL_STATE: object) => {
			const store = getStore(MIDDLEWARES, INITIAL_STATE);

			expect(() => {
				store.dispatch(claimRequestAction);
			}).toThrow();
			const actions = store.getActions();
			expect(actions).toHaveLength(0);
		}
	);
});
