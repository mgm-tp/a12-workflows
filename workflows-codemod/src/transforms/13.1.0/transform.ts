/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { type CallExpression, type ImportSpecifier, Node, type SourceFile, SyntaxKind } from "ts-morph";

import type { Recipe } from "@com.mgmtp.a12.devtools/codemod";

const WORKFLOWS_CORE = "@com.mgmtp.a12.workflows/workflows-core";
const OVERVIEW_ENGINE_CORE = "@com.mgmtp.a12.overviewengine/overviewengine-core";
const CLIENT_CORE = "@com.mgmtp.a12.client/client-core";

const imports: [name: string, moduleSpecifier: string][] = [
	["addDataHandlers", CLIENT_CORE],
	["OverviewEngineFactories", OVERVIEW_ENGINE_CORE],
	["WorkflowsFactories", WORKFLOWS_CORE]
];

/**
 * Removes the explicit registration of the Workflows data providers, which `withWorkflows` takes care of since 13.1.0:
 * `addDataHandlers(...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader()))`.
 *
 * Conservative: only applies to projects using `withWorkflows` and `withOverviewEngine` and only removes this exact
 * registration, passed to `combineFeatures`. Any other
 * use of `WorkflowsFactories.createDataLoader()` is reported for manual migration.
 */
export const removeExplicitWorkflowsDataProvidersRecipe: Recipe = {
	metadata: {
		id: "remove-explicit-workflows-data-providers",
		description: "Removes the explicit registration of the Workflows data providers, which withWorkflows now does",
		supportedVersions: "^13.1.0"
	},

	execute(project): void {
		const sourceFiles = project.getSourceFiles();
		const usesFeature = (name: string, moduleSpecifier: string) =>
			sourceFiles.some((sourceFile) => importsName(sourceFile, name, moduleSpecifier));
		if (!usesFeature("withWorkflows", WORKFLOWS_CORE) || !usesFeature("withOverviewEngine", OVERVIEW_ENGINE_CORE)) {
			return;
		}

		for (const sourceFile of sourceFiles) {
			if (
				!importsName(sourceFile, "combineFeatures", CLIENT_CORE) ||
				!imports.every(([name, moduleSpecifier]) => importsName(sourceFile, name, moduleSpecifier))
			) {
				continue;
			}
			const registrations = sourceFile.getDescendantsOfKind(SyntaxKind.CallExpression).filter(isExplicitRegistration);
			if (registrations.length > 0) {
				registrations.forEach(remove);
				removeUnusedImports(sourceFile);
			}
		}

		for (const sourceFile of sourceFiles) {
			for (const call of sourceFile.getDescendantsOfKind(SyntaxKind.CallExpression)) {
				if (call.getExpression().getText() === "WorkflowsFactories.createDataLoader") {
					console.warn(
						`${sourceFile.getFilePath()}:${call.getStartLineNumber()}: remove the explicit Workflows data loader manually, withWorkflows registers the Workflows data providers itself. Move an Overview Engine module configuration passed along with it to overviewEngine.moduleConfig first, otherwise task lists no longer use it.`
					);
				}
			}
		}
	}
};

function findNamedImport(sourceFile: SourceFile, name: string, moduleSpecifier: string): ImportSpecifier | undefined {
	return sourceFile
		.getImportDeclarations()
		.filter((declaration) => declaration.getModuleSpecifierValue() === moduleSpecifier)
		.flatMap((declaration) => declaration.getNamedImports())
		.find((namedImport) => namedImport.getName() === name && !namedImport.getAliasNode());
}

function importsName(sourceFile: SourceFile, name: string, moduleSpecifier: string): boolean {
	return findNamedImport(sourceFile, name, moduleSpecifier) !== undefined;
}

/** Matches `addDataHandlers(..., ...OverviewEngineFactories.createDataProviders(WorkflowsFactories.createDataLoader()), ...)`. */
function isExplicitRegistration(call: CallExpression): boolean {
	const spread = call.getParent();
	const addDataHandlers = spread?.getParent();
	return (
		call.getExpression().getText() === "OverviewEngineFactories.createDataProviders" &&
		call.getArguments().length === 1 &&
		call.getArguments()[0]!.getText().replace(/\s/g, "") === "WorkflowsFactories.createDataLoader()" &&
		Node.isSpreadElement(spread) &&
		Node.isCallExpression(addDataHandlers) &&
		addDataHandlers.getExpression().getText() === "addDataHandlers" &&
		(addDataHandlers.getArguments().length > 1 || isArgumentOfCombineFeatures(addDataHandlers))
	);
}

function isArgumentOfCombineFeatures(node: Node): boolean {
	const parent = node.getParent();
	return (
		Node.isCallExpression(parent) &&
		parent.getExpression().getText() === "combineFeatures" &&
		parent.getArguments().includes(node)
	);
}

/** Removes the spread from `addDataHandlers`, or `addDataHandlers` itself if the spread is its only argument. */
function remove(call: CallExpression): void {
	const spread = call.getParentIfKindOrThrow(SyntaxKind.SpreadElement);
	const addDataHandlers = spread.getParentIfKindOrThrow(SyntaxKind.CallExpression);
	if (addDataHandlers.getArguments().length > 1) {
		addDataHandlers.removeArgument(spread);
	} else {
		addDataHandlers.getParentIfKindOrThrow(SyntaxKind.CallExpression).removeArgument(addDataHandlers);
	}
}

function removeUnusedImports(sourceFile: SourceFile): void {
	for (const [name, moduleSpecifier] of imports) {
		const isUsed = sourceFile
			.getDescendantsOfKind(SyntaxKind.Identifier)
			.some(
				(identifier) =>
					identifier.getText() === name && !identifier.getFirstAncestorByKind(SyntaxKind.ImportDeclaration)
			);
		if (isUsed) {
			continue;
		}
		const namedImport = findNamedImport(sourceFile, name, moduleSpecifier)!;
		const declaration = namedImport.getImportDeclaration();
		namedImport.remove();
		if (declaration.getNamedImports().length === 0 && !declaration.getDefaultImport()) {
			declaration.remove();
		}
	}
}
