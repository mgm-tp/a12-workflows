/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */


import { defineConfig } from "vitest/config";

export default defineConfig({
    test: {
        globals: true,
        environment: "jsdom",
        root: "src",
        include: ["tests/**/*.test.ts"],
        exclude: ["**/resources/**", "**/testUtils/**", "**/testData/**"],
        testTimeout: 200000,
        coverage: {
            provider: "v8",
            reportsDirectory: "../../build/reports/frontend_coverage/workflows-core",
            reporter: ["text", "text-summary", "lcov"],
            include: ["**/*.{ts,tsx}"],
            exclude: [
                "**/lib/**",
                "**/node_modules/**",
                "**/bpmn-js/**",
                "**/diagram-js/**",
                "**/react-dnd/**",
                "**/dnd-core/**",
                "**/antlr4/**"
            ]
        },
        server: {
            deps: {
                inline: [
                    "bpmn-js",
                    "diagram-js",
                    "react-dnd",
                    "dnd-core",
                    "@react-dnd",
                    "antlr4",
                    /@com\.mgmtp\.a12\./,
                ]
            }
        },
        alias: {
            '\\.svg$': './tests/__mocks__/svgMock.ts',
        },
    },
});
