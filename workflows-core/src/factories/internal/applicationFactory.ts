/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import {
	setConfigured,
	addPlatformSagas,
	type RequireFeatures,
	addAdditionalMiddlewares,
	type A12ApplicationConfig,
	type ApplicationWithConfiguredFeature
} from "@com.mgmtp.a12.client/client-core";

import { type WorkflowsMiddlewareInclusions, type WorkflowsMiddlewareOptions } from "../../middlewares/index.js";
import { createWorkflowsDataProviders } from "../../data/internal/workflowsDataProviders.js";

import { WorkflowsFactories } from "./WorkflowsFactories.js";

// we use module augmentation to extend the A12ApplicationConfig type with more options
// for users, this is applied once they import anything from this file
declare module "@com.mgmtp.a12.client/client-core" {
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
 * Compose this helper together with {@link withWorkflowsDataHandlers} and
 * {@link withWorkflowsMiddlewares} using `combineFeatures`, or use the
 * convenience wrapper {@link withWorkflows} to apply all three at once.
 *
 * @experimental
 */
export const withWorkflowsPlatformSagas = <T extends ApplicationWithWorkflowsConfig>(cfg: T) =>
	addPlatformSagas(...WorkflowsFactories.createApplicationSagas())(cfg);

/**
 * Adds the Workflows Redux middlewares to an A12 application configuration.
 *
 * Middleware options and inclusions are read from `cfg.workflows` if present;
 * otherwise the built-in defaults are used. Compose this helper together with
 * {@link withWorkflowsDataHandlers} and {@link withWorkflowsPlatformSagas}, or
 * use the convenience wrapper {@link withWorkflows} to apply all three at once.
 *
 * @experimental
 */
export const withWorkflowsMiddlewares = <T extends ApplicationWithWorkflowsConfig>(cfg: T) =>
	addAdditionalMiddlewares(
		...WorkflowsFactories.createMiddlewaresFromOptions(
			cfg?.workflows?.middlewareOptions,
			cfg?.workflows?.middlewareInclusions
		)
	)(cfg);

/**
 * Registers the Overview Engine data providers that load Workflows task lists.
 *
 * The providers only handle activities whose descriptor `view` is `WorkflowsConstants.TASK_LIST_VIEW`. Their data
 * loader restricts task list queries to documents representing a live task and delegates to the application's
 * overview data loader (`overviewEngine.dataLoader` of the initial configuration, if set, otherwise the Overview
 * Engine's default data loader). All other overviews are left to the data providers registered by
 * `withOverviewEngine`, so a custom overview data loader keeps working for them.
 *
 * The providers are prepended to the configured data handlers, so they take precedence regardless of whether this
 * feature is applied before or after `withOverviewEngine`.
 *
 * @experimental
 */
export const withWorkflowsDataHandlers = <T extends ApplicationWithWorkflowsConfig>(cfg: T): T => {
	const workflowsDataProviders = createWorkflowsDataProviders(
		cfg.overviewEngine?.dataLoader,
		cfg.overviewEngine?.moduleConfig
	);
	return {
		...cfg,
		config: {
			...cfg.config,
			dataHandlers: [...workflowsDataProviders, ...(cfg.config.dataHandlers ?? [])]
		}
	};
};

/**
 * Integrates Workflows: registers the Workflows data handlers ({@link withWorkflowsDataHandlers}), platform sagas
 * ({@link withWorkflowsPlatformSagas}) and middlewares ({@link withWorkflowsMiddlewares}).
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
		withWorkflowsMiddlewares(withWorkflowsPlatformSagas(withWorkflowsDataHandlers(cfg)))
	);
