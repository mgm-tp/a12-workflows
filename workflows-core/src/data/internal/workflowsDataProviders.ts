/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import type { SagaGenerator } from "typed-redux-saga";

import type { DataProvider } from "@com.mgmtp.a12.client/client-core";
import {
	type OverviewEngineDataLoader,
	OverviewEngineFactories
} from "@com.mgmtp.a12.overviewengine/overviewengine-core";

import { WorkflowsConstants } from "../../utils/index.js";

import { createWorkflowsDataLoader } from "./workflowsDataLoader.js";

/**
 * Creates the Overview Engine data providers for Workflows task lists.
 *
 * The providers are the Overview Engine's data providers, using the Workflows data loader on top of `baseDataLoader`.
 * Their `canHandle` is narrowed to activities whose descriptor `view` is `WorkflowsConstants.TASK_LIST_VIEW` (task
 * lists and task forms). For those activities, the Overview Engine's own `canHandle` still decides, so task forms are
 * only handled if their scene directly contains an overview model. Data holders of any other activity are left to the
 * application's other data handlers.
 *
 * @param baseDataLoader the data loader the Workflows data loader delegates to, defaults to the Overview Engine's
 * default data loader
 * @param moduleConfig the Overview Engine module configuration
 * @internal
 */
export function createWorkflowsDataProviders(
	baseDataLoader?: OverviewEngineDataLoader,
	moduleConfig?: OverviewEngineFactories.ModuleConfig
): DataProvider[] {
	return OverviewEngineFactories.createDataProviders(createWorkflowsDataLoader(baseDataLoader), moduleConfig).map(
		restrictToTaskListActivities
	);
}

function restrictToTaskListActivities(dataProvider: DataProvider): DataProvider {
	return {
		name: `Workflows${dataProvider.name}`,
		canHandle(config: DataProvider.CanHandleConfig): boolean {
			const descriptor = config.activities[config.activityId]?.descriptor;
			return descriptor?.view === WorkflowsConstants.TASK_LIST_VIEW && dataProvider.canHandle(config);
		},
		*provideData(config: DataProvider.ProvideDataConfig): SagaGenerator<void> {
			yield* dataProvider.provideData(config);
		}
	};
}
