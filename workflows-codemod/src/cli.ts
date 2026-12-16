/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { createRequire } from "node:module";

import { createCodemodCLI } from "@com.mgmtp.a12.devtools/codemod";

import { recipes } from "./recipes.js";

const { version } = createRequire(import.meta.url)("../package.json") as { version: string };

createCodemodCLI({
	name: "workflows-codemod",
	version,
	description: "Migrates A12 Workflows frontend code to a target Workflows version.",
	recipes
});
