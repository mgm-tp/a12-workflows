/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import {
	setConfigured,
	combineFeatures,
	addPlatformSagas,
	type RequireFeatures,
	addAdditionalMiddlewares,
	type A12ApplicationConfig,
	type ApplicationWithConfiguredFeature
} from "@com.mgmtp.a12.client/client-core/lib/core/application/index.js";

import { WorkflowsMiddlewareInclusions, WorkflowsMiddlewareOptions } from "../../middlewares/index.js";

import { WorkflowsFactories } from "./WorkflowsFactories.js";

// we use module augmentation to extend the A12ApplicationConfig type with more options
// for users, this is applied once they import anything from this file
declare module "@com.mgmtp.a12.client/client-core/lib/core/application/internal/factories/applicationConfig.js" {
	interface A12ApplicationConfig {
		readonly workflows?: {
			middlewareOptions: WorkflowsMiddlewareOptions;
			middlewareInclusions: WorkflowsMiddlewareInclusions;
		};
	}
}

/**
 * Constrains an `A12ApplicationConfig` to include the `workflows` feature slot
 * so that TypeScript can verify it has not already been configured.
 *
 * @experimental
 */
export type ApplicationWithWorkflowsConfig = RequireFeatures<A12ApplicationConfig, { workflows?: never }>;

/**
 * Adds the Workflows platform sagas to an A12 application configuration.
 *
 * Compose this helper together with {@link withWorkflowsMiddlewares} using
 * `combineFeatures`, or use the convenience wrapper {@link withWorkflows} to
 * apply both at once.
 *
 * @experimental
 */
export const withWorkflowsPlatformSagas = <T extends ApplicationWithWorkflowsConfig>(cfg: T) =>
	addPlatformSagas<T>(...WorkflowsFactories.createApplicationSagas())(cfg);

/**
 * Adds the Workflows Redux middlewares to an A12 application configuration.
 *
 * Middleware options and inclusions are read from `cfg.workflows` if present;
 * otherwise the built-in defaults are used. Compose this helper together with
 * {@link withWorkflowsPlatformSagas}, or use the convenience wrapper
 * {@link withWorkflows} to apply both at once.
 *
 * @experimental
 */
export const withWorkflowsMiddlewares = <T extends ApplicationWithWorkflowsConfig>(cfg: T) =>
	addAdditionalMiddlewares<T>(
		...WorkflowsFactories.createMiddlewaresFromOptions(
			cfg?.workflows?.middlewareOptions,
			cfg?.workflows?.middlewareInclusions
		)
	)(cfg);

/**
 * Integrates Workflows: registers the Workflows platform sagas ({@link withWorkflowsPlatformSagas}) and middlewares
 * ({@link withWorkflowsMiddlewares}).
 *
 * @experimental
 *
 * @example
 * ```typescript
 * import { withWorkflows } from "@com.mgmtp.a12.workflows/workflows-core";
 *
 * const appConfig = withWorkflows(baseConfig);
 * ```
 */
export const withWorkflows = <T extends ApplicationWithWorkflowsConfig>(
	cfg: T
): ApplicationWithConfiguredFeature<T, "workflows"> =>
	setConfigured<T, "workflows">("workflows")(
		combineFeatures(withWorkflowsPlatformSagas, withWorkflowsMiddlewares)(cfg)
	);
