/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import notice from "eslint-plugin-notice";
import eslintConfigPrettier from "eslint-config-prettier";

import {reactRecommended} from "@com.mgmtp.a12.devtools/eslint-config";


export default [
    ...reactRecommended,
	{
		plugins: {
			notice
		},

		rules: {
			"@typescript-eslint/no-empty-object-type": "warn",
			"@typescript-eslint/no-unsafe-function-type": "warn",
			"@typescript-eslint/no-explicit-any": "warn",
			"@typescript-eslint/no-namespace": "off",
			"@typescript-eslint/no-empty-function": "warn",
			"@typescript-eslint/ban-ts-comment": "warn",
			"@typescript-eslint/no-unused-vars": [
				"warn",
				{
					ignoreRestSiblings: true
				}
			],

			curly: "error",
			"no-inner-declarations": "off",

			"react/display-name": "off",
			"react/prop-types": "off",
			"react/react-in-jsx-scope": "off",
			"react-hooks/rules-of-hooks": "error",
			"react-hooks/exhaustive-deps": "error",

			"import/no-extraneous-dependencies": "error",

			"notice/notice": [
				"error",
				{
					templateFile: "./header.js",
					onNonMatchingHeader: "replace",
					chars: 5000
				}
			]
		}
	},

	{
		files: ["./**/*.ts", "./**/*.tsx", "./**/*.js", "./**/*.jsx"]
	},

	{
		ignores: [
			"node_modules",
			"**/*.d.ts",
			"./**/node_modules",
			"target",
			"lib",
			"build",
			"header.js",
		]
	},
	eslintConfigPrettier
];
