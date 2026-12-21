/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { type Recipe, migrateImports, type ImportMigrationConfiguration } from "@com.mgmtp.a12.devtools/codemod";

const packageName = "@com.mgmtp.a12.workflows/workflows-core";

const migrationConfig: ImportMigrationConfiguration = {
	pathMigrations: [
		{ from: `${packageName}/lib/**/*.js`, to: packageName },
		{ from: `${packageName}/lib/**/*`, to: packageName }
	]
};

export const preferTopLevelImportsRecipe: Recipe = {
	metadata: {
		id: "prefer-top-level-imports",
		description: "Migrates Workflows imports from deep paths to top-level namespace imports",
		supportedVersions: "^12.2.0"
	},

	execute(project): void {
		const sourceFiles = project.getSourceFiles();

		for (const sourceFile of sourceFiles) {
			migrateImports(sourceFile, migrationConfig);
		}
	}
};
