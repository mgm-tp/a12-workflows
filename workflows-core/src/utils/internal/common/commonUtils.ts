/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import jsonPath from "jsonpath";

import { Activity } from "@com.mgmtp.a12.client/client-core";
import { DocumentModel, DocumentServiceFactory } from "@com.mgmtp.a12.kernel/kernel-md-facade";

import { WorkflowsConstants } from "../constants.js";

export function isTaskOverview(activity: Activity) {
	return activity.descriptor.view === WorkflowsConstants.TASK_LIST_VIEW;
}

export function findA12wfObject(object: object): object {
	return jsonPath.value(object, "$..A12WF");
}

/**
 * Returns the form key of a task document, as the activity showing the task form carries it in its descriptor.
 */
export function findTaskFormKey(taskDocument: object): string | undefined {
	const A12WF = findA12wfObject(taskDocument) as { TaskDefinition: { FormKey?: string; Key?: string } };
	return A12WF.TaskDefinition.FormKey ?? A12WF.TaskDefinition.Key;
}

/**
 * Returns the descriptor of the activity that shows the form of a task document opened from a task list, before its
 * form key is added (see {@link findTaskFormKey}).
 */
export function taskFormActivityDescriptor(
	taskListDescriptor: Activity.Descriptor,
	documentId: string
): Activity.Descriptor {
	return { ...taskListDescriptor, model: documentId.split("/")[0], instance: documentId };
}

export function findPathToA12wfGroup(documentModel: DocumentModel): string | undefined {
	const a12wfGroupId = findA12wfGroupId(documentModel.content.modelRoot);
	if (!a12wfGroupId) {
		return undefined;
	}

	const documentModelSearchService = new DocumentServiceFactory().getDocumentModelSearchService(documentModel);

	const modelPathToA12wfGroup = documentModelSearchService.getPathById(a12wfGroupId);
	if (!modelPathToA12wfGroup) {
		return undefined;
	}

	let pathToA12wfGroup = "";
	modelPathToA12wfGroup.forEach((element) => {
		pathToA12wfGroup = pathToA12wfGroup + `.${element.elementName}`;
	});
	// Remove first dot in path
	return pathToA12wfGroup.substring(1);
}

function findA12wfGroupId(element: DocumentModel.Group): string | undefined {
	const a12wfGroupElement = element.elements.find((element) => element.name === "A12WF");
	if (a12wfGroupElement) {
		return a12wfGroupElement.id;
	}

	for (const child of element.elements) {
		if (child.type === "Group") {
			const a12wfGroupId = findA12wfGroupId(child);
			return a12wfGroupId;
		}
	}
	return undefined;
}
