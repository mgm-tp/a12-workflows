/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { call, put, type SagaGenerator } from "typed-redux-saga";

import { DocumentModel } from "@com.mgmtp.a12.kernel/kernel-md-facade";
import { ActivityActions, type Selector, StoreSagas, ModelSelectors } from "@com.mgmtp.a12.client/client-core";
import type { Model as ModelApi } from "@com.mgmtp.a12.base/base-model-api";

export namespace CdmUtils {
	export const CDM_ANNOTATION_NAME = "cdm.queryRoot";

	export function checkIfDocumentModelIsCDM(documentModel: DocumentModel): boolean {
		return documentModel.header.annotations?.some((it) => it.name == CDM_ANNOTATION_NAME && it.value != null) ?? false;
	}

	export function removeCdmNameFromRef(docRef: string): string {
		return docRef.split("/").slice(1).join("/");
	}

	export function* loadRootDocumentModelOfCDM(
		cdm: DocumentModel,
		activityId: string
	): SagaGenerator<DocumentModel | undefined> {
		const rootDocumentModelName = cdm.header.annotations?.find((it) => it.name == CdmUtils.CDM_ANNOTATION_NAME)?.value;

		if (!rootDocumentModelName) {
			const msg = `Failed to load root document model for CDM ${cdm.header.id}.`;
			yield* put(ActivityActions.error({ operationType: "loading", activityId: activityId, error: msg }));
			return undefined;
		}
		const rootDocumentModel = yield* call(StoreSagas.waitForStateChange, modelLoadedByName(rootDocumentModelName));
		return rootDocumentModel as DocumentModel;
	}

	function modelLoadedByName(
		modelName: string
	): Selector<{ stateChanged: boolean; returnValue: ModelApi | undefined }> {
		return (state) => {
			const model = ModelSelectors.modelByName(modelName)(state);
			if (model === undefined) {
				const error = ModelSelectors.modelErrorByName(modelName)(state);
				return { stateChanged: error !== undefined, returnValue: undefined };
			}

			return { stateChanged: true, returnValue: model };
		};
	}
}
