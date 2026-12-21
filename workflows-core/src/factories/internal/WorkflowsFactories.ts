/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { Middleware } from "redux";

import { ActivityReducers } from "@com.mgmtp.a12.client/client-core/lib/core/activity/index.js";
import { ApplicationSaga, Module } from "@com.mgmtp.a12.client/client-core/lib/core/application/index.js";
import { OverviewEngineDataLoader } from "@com.mgmtp.a12.overviewengine/overviewengine-core/lib/main/client-extensions/index.js";

import {
	WorkflowsMiddlewareInclusions,
	WorkflowsMiddlewareOptions,
	workflowsMiddlewares
} from "../../middlewares/index.js";
import { workflowsSagas } from "../../sagas/index.js";
import { workflowsDataLoader } from "../../data/workflowsDataLoader.js";

/**
 * Namespace of factory functions for integrating A12 Workflows into an A12 BAP
 * client application using the classic module-based registration approach.
 *
 * The module from {@link WorkflowsFactories.createModule} contains only the middlewares. The sagas that handle
 * the `.started` actions must be registered as platform sagas as well, see
 * {@link WorkflowsFactories.createApplicationSagas}.
 *
 * Applications using the Composable Client API can use the experimental `withWorkflows` helper instead, or
 * `withWorkflowsPlatformSagas` and `withWorkflowsMiddlewares` separately. All of them are exported from the
 * package root.
 *
 * @example
 * ```typescript
 * import { WorkflowsFactories } from "@com.mgmtp.a12.workflows/workflows-core";
 *
 * ModuleRegistryProvider.getInstance().addModule(WorkflowsFactories.createModule());
 *
 * return ApplicationFactories.createApplicationSetup({
 * 	...otherConfigurations,
 * 	overridePlatformSagas: [...otherSagas, ...WorkflowsFactories.createApplicationSagas()]
 * });
 * ```
 */
export namespace WorkflowsFactories {
	/**
	 * Creates the A12 client `Module` descriptor for the Workflows integration.
	 *
	 * The module bundles the default middlewares and an empty data-reducer set
	 * under the id `"WorkflowsClientModule"`. Register the returned module with
	 * the A12 application during bootstrap, together with the sagas from
	 * {@link createApplicationSagas}; the module does not contain them.
	 */
	export function createModule(): Module {
		return {
			id: "WorkflowsClientModule",
			dataReducers: createDataReducers,
			middlewares: createMiddlewares,
			views: () => viewComponentProvider
		};
	}

	/** Workflows middlewares with built-in defaults; see {@link createMiddlewaresFromOptions} to customise. */
	export const createMiddlewares: () => Middleware[] = () => workflowsMiddlewares();

	/** Workflows middlewares with explicit options and inclusions; see {@link workflowsMiddlewares}. */
	export const createMiddlewaresFromOptions: (
		options?: WorkflowsMiddlewareOptions,
		inclusions?: WorkflowsMiddlewareInclusions
	) => Middleware[] = (options, inclusions) => workflowsMiddlewares(options, inclusions);

	/**
	 * Overview Engine data loader for Workflows task lists.
	 *
	 * For activities whose descriptor `view` is `WorkflowsConstants.TASK_LIST_VIEW`, it restricts list-document
	 * queries to documents representing a live task. All other activities are delegated unchanged to the Overview
	 * Engine's default data loader, so it replaces rather than wraps a custom overview data loader.
	 */
	export const createDataLoader: () => OverviewEngineDataLoader = () => workflowsDataLoader;

	/** Workflows registers no activity data reducers; always returns an empty array. */
	export const createDataReducers: () => ActivityReducers.DataReducer[] = () => [];

	/** Saga descriptors to register as platform sagas during bootstrap; see {@link workflowsSagas}. */
	export const createApplicationSagas: () => ApplicationSaga.Descriptor[] = () => workflowsSagas;

	/** Workflows registers no view components; always returns `undefined`. */
	export const viewComponentProvider = () => {
		return undefined;
	};
}
