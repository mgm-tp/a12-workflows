/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { ModuleRegistryProvider } from "@com.mgmtp.a12.client/client-core/lib/core/application/index.js";

import { WorkflowsFactories } from "../../factories/index.js";

describe("Workflows Factories ...", () => {
	it("does not throw error", () => {
		expect(() => ModuleRegistryProvider.getInstance().addModule(WorkflowsFactories.createModule())).not.toThrowError();
	});
});
