/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { applyTransform } from "@hypermod/utils";

import transformer from "../transform.js";

function inputWithDataProvider(dataProviderExpression: string): string {
	return `
			import { TaskOverviewDataProvider } from "@com.mgmtp.a12.workflows/workflows-core/lib/data/taskOverviewDataProvider";

			export function setup(): PreviewAppClientSetup {
				const dataHandlers: DataProvider[] = [
				    createCddDataProvider(),
				    createEmptyDocumentDataProvider(),
				    ${dataProviderExpression},
				    RelationshipFactories.createRelationshipDataProvider(),
				    TreeEngineFactories.createDataProvider(),
				    ...OverviewEngineFactories.createDataProviders(),
				    TreeEngineServerConnectorFactories.createDataProvider({ preloadChildNodes: true }),
				    platformSingleDocumentDataProvider,
				];
			}
		`;
}

const expectedOutput = `
			"import { WorkflowsFactories } from "@com.mgmtp.a12.workflows/workflows-core/lib/factories";

						export function setup(): PreviewAppClientSetup {
							const dataHandlers: DataProvider[] = [
							    createCddDataProvider(),
							    createEmptyDocumentDataProvider(),
							    RelationshipFactories.createRelationshipDataProvider(),
							    TreeEngineFactories.createDataProvider(),
							    ...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader()),
							    TreeEngineServerConnectorFactories.createDataProvider({ preloadChildNodes: true }),
							    platformSingleDocumentDataProvider,
							];
						}"
		`;

it("should insert workflowsDataLoader as argument into Overview Engine's dataProvider and remove new TaskOverviewDataProvider()", async () => {
	const result = await applyTransform(transformer, inputWithDataProvider("new TaskOverviewDataProvider()"), {
		parser: "ts"
	});

	expect(result).toMatchInlineSnapshot(expectedOutput);
});

it("should insert workflowsDataLoader as argument into Overview Engine's dataProvider and remove taskOverviewDataProvider", async () => {
	const result = await applyTransform(transformer, inputWithDataProvider("taskOverviewDataProvider"), { parser: "ts" });

	expect(result).toMatchInlineSnapshot(expectedOutput);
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
		const result = await applyTransform(transformer, testCase, { parser: "ts" });

		// Ignore whitespace differences for comparison
		const normalizedResult = result.replace(/\s+/g, "");
		const normalizedTestCase = testCase.replace(/\s+/g, "");
		expect(normalizedResult).toBe(normalizedTestCase);
	}
});
