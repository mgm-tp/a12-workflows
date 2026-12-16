/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { testRecipe } from "@com.mgmtp.a12.devtools/codemod";

import { preferTopLevelImportsRecipe } from "../transform.js";

describe("preferTopLevelImports", () => {
	it("should migrate properly", async () => {
		await expect(
			testRecipe(
				preferTopLevelImportsRecipe,
				`import * as React from "react";
import { useSelector } from "react-redux";

import { workflowsSagas } from "@com.mgmtp.a12.workflows/workflows-core/lib/sagas/index.js";
import { workflowsMiddlewares } from "@com.mgmtp.a12.workflows/workflows-core/lib/middlewares";

import { something } from "../somewhere.js";
`
			)
		).resolves.toMatchInlineSnapshot(`
          "import * as React from "react";
          import { useSelector } from "react-redux";

          import { workflowsSagas, workflowsMiddlewares } from "@com.mgmtp.a12.workflows/workflows-core";
          import { something } from "../somewhere.js";
          "
        `);
	});

	it("should rewrite an internal deep path to the package root as well", async () => {
		await expect(
			testRecipe(
				preferTopLevelImportsRecipe,
				`import { assignTaskSaga } from "@com.mgmtp.a12.workflows/workflows-core/lib/sagas/internal/assignTaskSaga.js";
`
			)
		).resolves.toBe(`import { assignTaskSaga } from "@com.mgmtp.a12.workflows/workflows-core";
`);
	});
});
