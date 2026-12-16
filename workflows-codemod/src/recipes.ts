/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import type { Recipe } from "@com.mgmtp.a12.devtools/codemod";

import { replaceTaskOverviewDataProviderRecipe } from "./transforms/12.0.0/transform.js";
import { preferTopLevelImportsRecipe } from "./transforms/12.2.0/transform.js";
import { removeExplicitWorkflowsDataProvidersRecipe } from "./transforms/13.1.0/transform.js";

/**
 * All recipes the CLI offers. A target version runs every recipe whose `supportedVersions`
 * range contains it, so `12.2.0` runs both 12.x recipes and `12.0.0` only the first.
 */
export const recipes: Recipe[] = [
	replaceTaskOverviewDataProviderRecipe,
	preferTopLevelImportsRecipe,
	removeExplicitWorkflowsDataProvidersRecipe
];
