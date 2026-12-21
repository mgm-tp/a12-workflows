/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { startProcessSaga } from "./internal/startProcessSaga.js";
import { sendMessageSaga } from "./internal/sendMessageSaga.js";
import { completeTaskSaga } from "./internal/completeTaskSaga.js";
import { assignTaskSaga } from "./internal/assignTaskSaga.js";
import { adaptAppModelSaga } from "./internal/adaptAppModelSaga.js";

/**
 * The ordered list of application saga descriptors for the A12 Workflows integration.
 *
 * Register these descriptors as platform sagas during application bootstrap so
 * that the Workflows Redux-Saga handlers are active for the lifetime of the
 * application. Use {@link WorkflowsFactories.createApplicationSagas} or
 * {@link withWorkflowsPlatformSagas} to obtain and register this list.
 */
export const workflowsSagas = [startProcessSaga, sendMessageSaga, completeTaskSaga, assignTaskSaga, adaptAppModelSaga];
