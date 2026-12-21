/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { ApplicationModel } from "@com.mgmtp.a12.client/client-core/lib/core/model/index.js";

export function findFlow(appModel: ApplicationModel, flowName: string): ApplicationModel.Flow | undefined {
	for (const module of appModel.content.modules) {
		for (const flow of module.flows) {
			if (flow.name === flowName) {
				return flow;
			}
		}
	}
	return undefined;
}
