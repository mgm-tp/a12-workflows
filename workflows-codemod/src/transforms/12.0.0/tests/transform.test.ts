/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { testRecipe } from "@com.mgmtp.a12.devtools/codemod";

import { replaceTaskOverviewDataProviderRecipe } from "../transform.js";

function inputWithDataProvider(dataProviderExpression: string): string {
	return `import { TaskOverviewDataProvider } from "@com.mgmtp.a12.workflows/workflows-core/lib/data/taskOverviewDataProvider";

export function setup(): PreviewAppClientSetup {
	const dataHandlers: DataProvider[] = [
		createCddDataProvider(),
		createEmptyDocumentDataProvider(),
		${dataProviderExpression},
		RelationshipFactories.createRelationshipDataProvider(),
		...OverviewEngineFactories.createDataProviders(),
		platformSingleDocumentDataProvider
	];
}
`;
}

it("should insert workflowsDataLoader as argument into Overview Engine's dataProvider and remove new TaskOverviewDataProvider()", async () => {
	const result = await testRecipe(
		replaceTaskOverviewDataProviderRecipe,
		inputWithDataProvider("new TaskOverviewDataProvider()")
	);

	expect(result).toMatchInlineSnapshot(`
		"import { WorkflowsFactories } from "@com.mgmtp.a12.workflows/workflows-core/lib/factories";

		export function setup(): PreviewAppClientSetup {
			const dataHandlers: DataProvider[] = [
				createCddDataProvider(),
				createEmptyDocumentDataProvider(),
				RelationshipFactories.createRelationshipDataProvider(),
				...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader()),
				platformSingleDocumentDataProvider
			];
		}
		"
	`);
});

it("should insert workflowsDataLoader as argument into Overview Engine's dataProvider and remove taskOverviewDataProvider", async () => {
	const result = await testRecipe(
		replaceTaskOverviewDataProviderRecipe,
		inputWithDataProvider("taskOverviewDataProvider")
	);

	expect(result).toBe(
		await testRecipe(replaceTaskOverviewDataProviderRecipe, inputWithDataProvider("new TaskOverviewDataProvider()"))
	);
});

it("should add WorkflowsFactories to an existing factories import", async () => {
	const result = await testRecipe(
		replaceTaskOverviewDataProviderRecipe,
		`import { taskOverviewDataProvider } from "@com.mgmtp.a12.workflows/workflows-core/lib/data/taskOverviewDataProvider";
import { WorkflowsSagas } from "@com.mgmtp.a12.workflows/workflows-core/lib/factories";

export const dataHandlers = [taskOverviewDataProvider, ...OverviewEngineFactories.createDataProviders()];
`
	);

	expect(result).toMatchInlineSnapshot(`
		"import { WorkflowsSagas, WorkflowsFactories } from "@com.mgmtp.a12.workflows/workflows-core/lib/factories";

		export const dataHandlers = [...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader())];
		"
	`);
});

it("should leave a TaskOverviewDataProvider outside the data provider list for manual migration", async () => {
	const result = await testRecipe(
		replaceTaskOverviewDataProviderRecipe,
		`import { TaskOverviewDataProvider } from "@com.mgmtp.a12.workflows/workflows-core/lib/data/taskOverviewDataProvider";

const taskOverview = new TaskOverviewDataProvider();

export const dataHandlers = [taskOverview, ...OverviewEngineFactories.createDataProviders()];
`
	);

	expect(result).toContain("const taskOverview = new TaskOverviewDataProvider();");
	expect(result).toContain("...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader())");
});

it("should leave a file untouched whose createDataProviders call is not spread into an array", async () => {
	const input = `import { taskOverviewDataProvider } from "@com.mgmtp.a12.workflows/workflows-core/lib/data/taskOverviewDataProvider";

const overviewEngineDataProviders = OverviewEngineFactories.createDataProviders();

export const dataHandlers = [taskOverviewDataProvider, ...overviewEngineDataProviders];
`;

	expect(await testRecipe(replaceTaskOverviewDataProviderRecipe, input)).toBe(input);
});

it("should remove the provider only from the array the createDataProviders call is spread into", async () => {
	const result = await testRecipe(
		replaceTaskOverviewDataProviderRecipe,
		`import { taskOverviewDataProvider } from "@com.mgmtp.a12.workflows/workflows-core/lib/data/taskOverviewDataProvider";

export const otherProviders = [taskOverviewDataProvider];

export const dataHandlers = [taskOverviewDataProvider, ...OverviewEngineFactories.createDataProviders()];
`
	);

	expect(result).toMatchInlineSnapshot(`
		"import { WorkflowsFactories } from "@com.mgmtp.a12.workflows/workflows-core/lib/factories";

		export const otherProviders = [taskOverviewDataProvider];

		export const dataHandlers = [...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader())];
		"
	`);
});

it("should remove a provider import whose specifier carries a file extension", async () => {
	const result = await testRecipe(
		replaceTaskOverviewDataProviderRecipe,
		`import { taskOverviewDataProvider } from "@com.mgmtp.a12.workflows/workflows-core/lib/data/taskOverviewDataProvider.js";

export const dataHandlers = [taskOverviewDataProvider, ...OverviewEngineFactories.createDataProviders()];
`
	);

	expect(result).not.toContain("taskOverviewDataProvider");
	expect(result).toContain("...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader())");
});

it("should be idempotent", async () => {
	const once = await testRecipe(
		replaceTaskOverviewDataProviderRecipe,
		inputWithDataProvider("taskOverviewDataProvider")
	);

	expect(await testRecipe(replaceTaskOverviewDataProviderRecipe, once)).toBe(once);
});

it("should not transform files without import of taskOverviewDataProvider and OverviewEngineFactories.createDataProviders call", async () => {
	const testCases = [
		`
    import { OtherFactory } from "@example/lib";
    import { taskOverviewDataProvider } from "@com.mgmtp.a12.workflows/workflows-core/lib/data/taskOverviewDataProvider";

    export function setup() {
      return [
        ...OtherFactory.createDataProviders(),
        taskOverviewDataProvider
      ];
    }
    `,
		`
    import { TaskOverviewDataProvider } from "@com.mgmtp.a12.workflows/workflows-core/lib/data/taskOverviewDataProvider";

    export function setup() {
      const dataProvider = new TaskOverviewDataProvider();
      return [dataProvider];
    }
    `,
		`
    import { OverviewEngineFactories } from "@com.mgmtp.a12.overviewengine/overviewengine-core/lib/main/client-extensions";

    export function setup() {
      return [
        ...OverviewEngineFactories.createApplicationSagas()
      ];
    }
    `,
		`
    import { OverviewEngineFactories } from "@com.mgmtp.a12.overviewengine/overviewengine-core/lib/main/client-extensions";

    export function setup() {
      return [
        ...OverviewEngineFactories.createDataProviders()
      ];
    }
    `
	];

	for (const testCase of testCases) {
		expect(await testRecipe(replaceTaskOverviewDataProviderRecipe, testCase)).toBe(testCase);
	}
});
