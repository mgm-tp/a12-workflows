/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { put, type SagaGenerator, select } from "typed-redux-saga";

import type { Action } from "@com.mgmtp.a12.client/typescript-fsa-redux-5-compat";
import {
	Activity,
	ActivityActions,
	ActivitySelectors,
	type ApplicationSaga,
	ApplicationModel,
	ModelActions,
	ModelSelectors,
	ViewSelectors
} from "@com.mgmtp.a12.client/client-core";
import { OverviewActivity } from "@com.mgmtp.a12.overviewengine/overviewengine-core";
import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging";

import { WorkflowsActions } from "../../actions/index.js";
import {
	appendScenesToFlow,
	findFlowReferenceByName,
	type FlowReference,
	isMatchedByScene
} from "../../utils/internal/appmodel/appmodelUtils.js";
import {
	findA12wfObject,
	findTaskFormKey,
	taskFormActivityDescriptor
} from "../../utils/internal/common/commonUtils.js";

import DocumentListData = OverviewActivity.Data.DocumentListData;
import adaptAppModel = WorkflowsActions.adaptAppModel;

type AdaptAppModelPayload = WorkflowsActions.AdaptAppModelPayload;
type PushPayload = ActivityActions.PushPayload;
type Scene = ApplicationModel.Scene;

const logger = LoggerFactory.getLogger("adaptAppModelSaga");

/**
 * The latest application model this saga derived from an application model in the store, keyed by that stored model.
 *
 * Redux-saga defers a `put` issued while another dispatch is processed until that dispatch finishes, so a second run
 * in the same batch (e.g. two task lists whose data is set together) still selects the stored model without the
 * scenes of the first run. Building on the pending model keeps the scenes of both runs, like the in-place update of
 * 13.0.2 did. Once a new model is stored, it is no key here and is used as is.
 */
const pendingApplicationModels = new WeakMap<ApplicationModel, ApplicationModel>();

export const adaptAppModelSaga: ApplicationSaga.Descriptor = {
	canHandle: (descriptor: Activity.Descriptor, action: Action<PushPayload>) => {
		return adaptAppModel.match(action);
	},
	handle: (action: Action<AdaptAppModelPayload>) => {
		logger.info("Handling matched Workflows/ADAPT_APP_MODEL action");
		logger.log(`Triggered by action: `, action);
		const result = adaptAppModelFun(
			action.payload.activityId,
			action.payload.flowName,
			action.payload.formComponentName
		);
		logger.log("Finished handling Workflows/ADAPT_APP_MODEL action");
		return result;
	}
};

export function getTaskForm(
	taskDocument: Activity.Data.Document | undefined
): { documentModelId: string; formKey: string } | undefined {
	if (!taskDocument) {
		return;
	}
	const A12WF = findA12wfObject(taskDocument) as { TaskDefinition: { FormKey: string } };
	return { documentModelId: taskDocument.modelId, formKey: A12WF.TaskDefinition.FormKey };
}

function* adaptAppModelFun(activityId: string, flowName: string, formComponentName: string): SagaGenerator<void> {
	const activity = yield* select(ActivitySelectors.activityById(activityId));
	if (!activity) {
		return;
	}
	const data = (yield* select(ActivitySelectors.data(activity.id))) as DocumentListData;
	const tasks = data.documents.flatMap((document) => {
		const taskForm = getTaskForm(document);
		return document && taskForm ? [{ document, taskForm }] : [];
	});
	if (tasks.length === 0) {
		return;
	}

	const storedApplicationModel = yield* select(ModelSelectors.applicationModel());
	const applicationModel = pendingApplicationModels.get(storedApplicationModel) ?? storedApplicationModel;
	const target = yield* resolveTargetFlow(activityId, applicationModel, flowName);
	if (target === undefined) {
		logger.warn(
			`Cannot add the generated task form scenes for the task list of model "${activity.descriptor.model}": ` +
				`there is no flow named "${flowName}" and no scene of the application model matches the task list ` +
				`activity. Clicking a task in this task list will not open its form.`
		);
		return;
	}
	const listDescriptors = target.isNamedFlow
		? []
		: [...(yield* select(ActivitySelectors.initiatingPath(activity.id))), activity].map(({ descriptor }) => descriptor);

	const handledSceneNames = sceneNames(applicationModel);
	const newScenes = new Array<Scene>();
	for (const { document, taskForm } of tasks) {
		const sceneName = generatedSceneName(taskForm.formKey);
		if (handledSceneNames.has(sceneName)) {
			continue;
		}
		handledSceneNames.add(sceneName);
		// Without the named flow, 13.0.2 and earlier generated no scenes, so the application model may model its own
		// scenes for the task forms instead. Generating one would shadow such a scene if it comes later in model order.
		const taskDescriptor = {
			...taskFormActivityDescriptor(activity.descriptor, document.id),
			formKey: findTaskFormKey(document)
		};
		if (target.isNamedFlow || !isMatchedByScene(applicationModel, [...listDescriptors, taskDescriptor])) {
			newScenes.push(buildScene(sceneName, taskForm.formKey, taskForm.documentModelId, formComponentName));
		}
	}
	if (newScenes.length > 0) {
		logger.info(
			`Adding ${newScenes.length} generated task form scene(s) to flow "${target.flow.flowName}" of module "${target.flow.moduleName}".`
		);
		const updatedApplicationModel = appendScenesToFlow(applicationModel, target.flow, newScenes);
		pendingApplicationModels.set(storedApplicationModel, updatedApplicationModel);
		yield* put(ModelActions.setApplicationModel({ model: updatedApplicationModel }));
	}
}

/**
 * Determines the flow that receives the generated task form scenes. The first flow with the given name (by default
 * `TaskFlow`) keeps receiving them, so existing application models behave as before. Without such a flow, they go to
 * the flow hosting the scene that client-core resolves for the task list activity (all match conditions of the scene
 * and its prior scenes evaluated against the activity and its initiating activities, first match in model order).
 */
function* resolveTargetFlow(
	activityId: string,
	applicationModel: ApplicationModel,
	flowName: string
): SagaGenerator<{ flow: FlowReference; isNamedFlow: boolean } | undefined> {
	const namedFlow = findFlowReferenceByName(applicationModel, flowName);
	if (namedFlow !== undefined) {
		return { flow: namedFlow, isNamedFlow: true };
	}
	const sceneReference = yield* select(ViewSelectors.sceneReferenceByActivityId(activityId));
	return (
		sceneReference && {
			flow: { moduleName: sceneReference.moduleName, flowName: sceneReference.flowName },
			isNamedFlow: false
		}
	);
}

/**
 * Names of all scenes of the application model. A generated scene is only added if no scene of that name exists in
 * any flow, so a modeled scene with the generated name keeps suppressing the generated one.
 */
function sceneNames(applicationModel: ApplicationModel): Set<string> {
	return new Set(
		applicationModel.content.modules.flatMap((module) =>
			module.flows.flatMap((flow) => flow.scenes.map((scene) => scene.name))
		)
	);
}

function generatedSceneName(formKey: string): string {
	return `_generated_${formKey}Scene`;
}

function buildScene(name: string, formKey: string, documentModel: string, formComponentName: string): Scene {
	return {
		name: name,
		description: `Scene for ${formKey}`,
		matchConditions: [
			{
				key: "model",
				mustEqual: documentModel
			},
			{
				key: "instance",
				isSet: true
			},
			{
				key: "formKey",
				mustEqual: formKey
			}
		],
		sceneChange: {
			onEnter: [
				{
					type: "VIEW_ADD",
					name: formComponentName,
					constraints: {
						type: "MasterDetail"
					},
					models: [
						{
							modelType: "form",
							name: formKey,
							documentModel: documentModel
						}
					]
				}
			]
		}
	};
}
