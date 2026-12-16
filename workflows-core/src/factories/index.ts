/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

export { WorkflowsFactories } from "./internal/WorkflowsFactories.js";
export {
	withWorkflows,
	withWorkflowsDataHandlers,
	withWorkflowsPlatformSagas,
	withWorkflowsMiddlewares,
	type ApplicationWithWorkflowsConfig
} from "./internal/applicationFactory.js";
