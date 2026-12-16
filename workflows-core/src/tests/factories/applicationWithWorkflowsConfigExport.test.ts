/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import {
	withWorkflows,
	withWorkflowsMiddlewares,
	withWorkflowsPlatformSagas,
	type ApplicationWithWorkflowsConfig
} from "../../index.js";

describe("ApplicationWithWorkflowsConfig root export", () => {
	it("is accepted by the three factory functions without a cast", () => {
		const cfg: ApplicationWithWorkflowsConfig = { config: {} } as ApplicationWithWorkflowsConfig;
		expect(() => {
			withWorkflows(cfg);
			withWorkflowsPlatformSagas(cfg);
			withWorkflowsMiddlewares(cfg);
		}).not.toThrow();
	});
});
