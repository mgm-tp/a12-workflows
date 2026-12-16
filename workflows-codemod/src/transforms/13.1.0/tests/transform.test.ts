/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { testRecipe } from "@com.mgmtp.a12.devtools/codemod";

import { removeExplicitWorkflowsDataProvidersRecipe } from "../transform.js";

const imports = `import { addDataHandlers, combineFeatures } from "@com.mgmtp.a12.client/client-core";
import { OverviewEngineFactories, withOverviewEngine } from "@com.mgmtp.a12.overviewengine/overviewengine-core";
import { WorkflowsFactories, withWorkflows } from "@com.mgmtp.a12.workflows/workflows-core";
`;

const migrate = (source: string) => testRecipe(removeExplicitWorkflowsDataProvidersRecipe, source);

describe("removeExplicitWorkflowsDataProviders", () => {
	it("removes the explicit registration and the imports only it used", async () => {
		expect(
			await migrate(`${imports}
export const setup = combineFeatures(
	addDataHandlers(...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader())),
	withOverviewEngine,
	withWorkflows
);
`)
		).toMatchInlineSnapshot(`
			"import { combineFeatures } from "@com.mgmtp.a12.client/client-core";
			import { withOverviewEngine } from "@com.mgmtp.a12.overviewengine/overviewengine-core";
			import { withWorkflows } from "@com.mgmtp.a12.workflows/workflows-core";

			export const setup = combineFeatures(
				withOverviewEngine,
				withWorkflows
			);
			"
		`);
	});

	it("keeps other data handlers registered together with it", async () => {
		expect(
			await migrate(`${imports}
export const setup = combineFeatures(
	addDataHandlers(myDataProvider, ...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader())),
	withOverviewEngine,
	withWorkflows
);
`)
		).toMatchInlineSnapshot(`
			"import { addDataHandlers, combineFeatures } from "@com.mgmtp.a12.client/client-core";
			import { withOverviewEngine } from "@com.mgmtp.a12.overviewengine/overviewengine-core";
			import { withWorkflows } from "@com.mgmtp.a12.workflows/workflows-core";

			export const setup = combineFeatures(
				addDataHandlers(myDataProvider),
				withOverviewEngine,
				withWorkflows
			);
			"
		`);
	});

	it("removes import declarations that become empty", async () => {
		expect(
			await migrate(`import { addDataHandlers, combineFeatures } from "@com.mgmtp.a12.client/client-core";
import { withOverviewEngine } from "@com.mgmtp.a12.overviewengine/overviewengine-core";
import { OverviewEngineFactories } from "@com.mgmtp.a12.overviewengine/overviewengine-core";
import { WorkflowsFactories, withWorkflows } from "@com.mgmtp.a12.workflows/workflows-core";

export const setup = combineFeatures(
	addDataHandlers(...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader())),
	withOverviewEngine,
	withWorkflows
);
`)
		).toMatchInlineSnapshot(`
			"import { combineFeatures } from "@com.mgmtp.a12.client/client-core";
			import { withOverviewEngine } from "@com.mgmtp.a12.overviewengine/overviewengine-core";
			import { withWorkflows } from "@com.mgmtp.a12.workflows/workflows-core";

			export const setup = combineFeatures(
				withOverviewEngine,
				withWorkflows
			);
			"
		`);
	});

	it("changes nothing if the project does not use withWorkflows", async () => {
		const source = `import { addDataHandlers, combineFeatures } from "@com.mgmtp.a12.client/client-core";
import { OverviewEngineFactories, withOverviewEngine } from "@com.mgmtp.a12.overviewengine/overviewengine-core";
import { WorkflowsFactories } from "@com.mgmtp.a12.workflows/workflows-core";

export const setup = combineFeatures(
	addDataHandlers(...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader())),
	withOverviewEngine
);
`;

		expect(await migrate(source)).toBe(source);
	});

	it("changes nothing if the project does not use withOverviewEngine", async () => {
		const source = `import { addDataHandlers, combineFeatures } from "@com.mgmtp.a12.client/client-core";
import { OverviewEngineFactories } from "@com.mgmtp.a12.overviewengine/overviewengine-core";
import { WorkflowsFactories, withWorkflows } from "@com.mgmtp.a12.workflows/workflows-core";

export const setup = combineFeatures(
	addDataHandlers(...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader())),
	withWorkflows
);
`;

		expect(await migrate(source)).toBe(source);
	});

	it("changes nothing if the registration is not passed to combineFeatures", async () => {
		const source = `${imports}
export const setup = combineFeatures(withOverviewEngine, withWorkflows);
export const feature = myFeature(
	addDataHandlers(...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader()))
);
`;

		expect(await migrate(source)).toBe(source);
	});

	it("changes nothing if a module config is passed", async () => {
		const source = `${imports}
export const setup = combineFeatures(
	addDataHandlers(...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader(), moduleConfig)),
	withOverviewEngine,
	withWorkflows
);
`;

		expect(await migrate(source)).toBe(source);
	});
});
