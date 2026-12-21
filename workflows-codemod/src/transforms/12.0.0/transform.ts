/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { API, Collection, FileInfo, JSCodeshift } from "jscodeshift";

export default function transformer(file: FileInfo, { jscodeshift: j }: API) {
	const source = j(file.source);

	const containsWorkflowsAndTaskOverviewImport =
		source
			.find(j.ImportDeclaration)
			.filter((path) => {
				const importSource = path.node.source.value as string;
				return (
					typeof importSource === "string" &&
					importSource.includes("workflows-core") &&
					importSource.includes("taskOverviewDataProvider")
				);
			})
			.size() > 0;

	const containsOverviewEngineFactoriesCall =
		source
			.find(j.CallExpression, {
				callee: {
					type: "MemberExpression",
					object: { name: "OverviewEngineFactories" },
					property: { name: "createDataProviders" }
				}
			})
			.size() > 0;

	if (!containsWorkflowsAndTaskOverviewImport || !containsOverviewEngineFactoriesCall) {
		return file.source;
	}

	transformationForA12WF1601(j, source);

	return source.toSource({ trailingComma: true, useTabs: true });
}

function transformationForA12WF1601(j: JSCodeshift, source: Collection<any>) {
	// Adjust imports
	source
		.find(j.ImportDeclaration, {
			source: { value: "@com.mgmtp.a12.workflows/workflows-core/lib/data/taskOverviewDataProvider" }
		})
		.remove();

	const factoriesPath = "@com.mgmtp.a12.workflows/workflows-core/lib/factories";
	const existingWFImport = source.find(j.ImportDeclaration, { source: { value: factoriesPath } });

	if (existingWFImport.length === 0) {
		source
			.get()
			.node.program.body.unshift(
				j.importDeclaration([j.importSpecifier(j.identifier("WorkflowsFactories"))], j.literal(factoriesPath))
			);
	} else {
		existingWFImport.forEach((path) => {
			const specs = path.node.specifiers;
			const alreadyImported =
				specs && specs.some((spec) => spec.type === "ImportSpecifier" && spec.imported.name === "WorkflowsFactories");
			if (!alreadyImported) {
				specs?.push(j.importSpecifier(j.identifier("WorkflowsFactories")));
			}
		});
	}

	// Remove TaskOverviewDataProvider()
	source.find(j.NewExpression, { callee: { name: "TaskOverviewDataProvider" } }).forEach((path) => j(path).remove());

	// Remove taskOverviewDataProvider
	source.find(j.ArrayExpression).forEach((path) => {
		path.node.elements = path.node.elements.filter((element) => {
			return !(element && element.type === "Identifier" && element.name === "taskOverviewDataProvider");
		});
	});

	// Insert WorkflowsFactories.createDataLoader() as argument into OverviewEngineFactories.createDataProviders()
	source
		.find(j.SpreadElement, {
			argument: {
				type: "CallExpression",
				callee: { object: { name: "OverviewEngineFactories" }, property: { name: "createDataProviders" } }
			}
		})
		.forEach((path) => {
			const callExpression: any = path.node.argument;
			callExpression.arguments = [
				j.callExpression(
					j.memberExpression(j.identifier("WorkflowsFactories"), j.identifier("createDataLoader"), false),
					[]
				)
			];
		});
}
