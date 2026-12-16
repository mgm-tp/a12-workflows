/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { type CallExpression, type ImportDeclaration, Node, type SourceFile, SyntaxKind } from "ts-morph";

import type { Recipe } from "@com.mgmtp.a12.devtools/codemod";

const factoriesModule = "@com.mgmtp.a12.workflows/workflows-core/lib/factories";

export const replaceTaskOverviewDataProviderRecipe: Recipe = {
	metadata: {
		id: "replace-task-overview-data-provider",
		description:
			"Replaces the dropped TaskOverviewDataProvider with WorkflowsFactories.createDataLoader() as argument of OverviewEngineFactories.createDataProviders()",
		supportedVersions: "^12.0.0"
	},

	execute(project): void {
		for (const sourceFile of project.getSourceFiles()) {
			replaceTaskOverviewDataProvider(sourceFile);
		}
	}
};

/**
 * Only touches files that import the task overview data provider from `workflows-core` and spread
 * `OverviewEngineFactories.createDataProviders()` into an array literal — anywhere else the provider
 * is not part of an Overview Engine setup this recipe knows how to rewrite. A file that only calls
 * `createDataProviders()` some other way, e.g. into a variable, is left alone: its provider import
 * no longer compiles, which points the project at the spot to migrate by hand.
 *
 * The provider is removed only from the array literals the call is spread into. Any other use, such
 * as a variable holding `new TaskOverviewDataProvider()`, is left in place: it no longer compiles
 * once the import is gone, which likewise marks it for manual migration.
 */
function replaceTaskOverviewDataProvider(sourceFile: SourceFile): void {
	const providerImports = sourceFile.getImportDeclarations().filter(isTaskOverviewDataProviderImport);
	const spreadCreateDataProvidersCalls = sourceFile
		.getDescendantsOfKind(SyntaxKind.CallExpression)
		.filter(isCreateDataProvidersCall)
		.filter((call) => Node.isSpreadElement(call.getParent()));

	if (providerImports.length === 0 || spreadCreateDataProvidersCalls.length === 0) {
		return;
	}

	providerImports.forEach((declaration) => declaration.remove());

	addWorkflowsFactoriesImport(sourceFile);

	for (const call of spreadCreateDataProvidersCalls) {
		const array = call.getParent()?.getParent();

		if (Node.isArrayLiteralExpression(array)) {
			array
				.getElements()
				.filter(isTaskOverviewDataProvider)
				.reverse()
				.forEach((element) => array.removeElement(element));
		}

		call.getArguments().forEach((argument) => call.removeArgument(argument));
		call.addArgument("WorkflowsFactories.createDataLoader()");
	}
}

function isTaskOverviewDataProviderImport(declaration: ImportDeclaration): boolean {
	const moduleSpecifier = declaration.getModuleSpecifierValue();

	return moduleSpecifier.includes("workflows-core") && moduleSpecifier.includes("taskOverviewDataProvider");
}

function isCreateDataProvidersCall(call: CallExpression): boolean {
	const callee = call.getExpression();

	return (
		Node.isPropertyAccessExpression(callee) &&
		callee.getName() === "createDataProviders" &&
		callee.getExpression().getText() === "OverviewEngineFactories"
	);
}

/**
 * `new TaskOverviewDataProvider()` or a `taskOverviewDataProvider` reference listed among the
 * data providers.
 */
function isTaskOverviewDataProvider(element: Node): boolean {
	if (Node.isNewExpression(element)) {
		return element.getExpression().getText() === "TaskOverviewDataProvider";
	}

	return Node.isIdentifier(element) && element.getText() === "taskOverviewDataProvider";
}

function addWorkflowsFactoriesImport(sourceFile: SourceFile): void {
	const factoriesImports = sourceFile
		.getImportDeclarations()
		.filter((declaration) => declaration.getModuleSpecifierValue() === factoriesModule);

	if (factoriesImports.length === 0) {
		sourceFile.insertImportDeclaration(0, { namedImports: ["WorkflowsFactories"], moduleSpecifier: factoriesModule });

		return;
	}

	for (const declaration of factoriesImports) {
		if (!declaration.getNamedImports().some((namedImport) => namedImport.getName() === "WorkflowsFactories")) {
			declaration.addNamedImport("WorkflowsFactories");
		}
	}
}
