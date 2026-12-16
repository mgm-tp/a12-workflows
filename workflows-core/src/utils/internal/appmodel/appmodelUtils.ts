/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

import { ApplicationModel } from "@com.mgmtp.a12.client/client-core";

/**
 * Identifies a flow of the application model by the names of its module and of the flow itself.
 * Flow names are only unique within a module, so both names are needed.
 */
export interface FlowReference {
	readonly moduleName: string;
	readonly flowName: string;
}

/**
 * Returns the reference of the first flow with the given name, searching all modules in model order.
 */
export function findFlowReferenceByName(appModel: ApplicationModel, flowName: string): FlowReference | undefined {
	for (const module of appModel.content.modules) {
		if (module.flows.some((flow) => flow.name === flowName)) {
			return { moduleName: module.name, flowName };
		}
	}
	return undefined;
}

/**
 * Returns a new application model in which the given scenes are appended to the referenced flow (the first flow of
 * that name in the first module of that name containing such a flow, as {@link findFlowReferenceByName} finds it).
 * The given application model is not modified; modules and flows that are not affected keep their identity.
 */
export function appendScenesToFlow(
	appModel: ApplicationModel,
	reference: FlowReference,
	scenes: ReadonlyArray<ApplicationModel.Scene>
): ApplicationModel {
	const modules = appModel.content.modules;
	const moduleIndex = modules.findIndex(
		(module) => module.name === reference.moduleName && module.flows.some((flow) => flow.name === reference.flowName)
	);
	const flows = modules[moduleIndex]?.flows ?? [];
	const flowIndex = flows.findIndex((flow) => flow.name === reference.flowName);
	if (flowIndex < 0) {
		return appModel;
	}
	return {
		...appModel,
		content: {
			...appModel.content,
			modules: modules.with(moduleIndex, {
				...modules[moduleIndex],
				flows: flows.with(flowIndex, {
					...flows[flowIndex],
					scenes: [...flows[flowIndex].scenes, ...scenes]
				})
			})
		}
	};
}

/**
 * Tells whether a scene of the application model matches an activity, evaluated like client-core resolves the scene
 * of an activity: a scene matches if its match conditions and those of its prior scenes hold for the descriptors of
 * the activity and of its initiating activities.
 *
 * @param descriptorPath descriptors of the initiating activities, outermost first, followed by the descriptor of the
 * activity itself
 */
export function isMatchedByScene(
	appModel: ApplicationModel,
	descriptorPath: ReadonlyArray<{ readonly [key: string]: unknown }>
): boolean {
	return appModel.content.modules.some((module) =>
		module.flows.some((flow) =>
			flow.scenes.some((scene) => {
				const scenePath = withPriorScenes(flow, scene);
				const offset = descriptorPath.length - scenePath.length;
				return (
					scenePath.length > 0 &&
					offset >= 0 &&
					scenePath.every(({ matchConditions }, index) =>
						matchConditions.every((matchCondition) =>
							ApplicationModel.MatchCondition.evaluate(matchCondition, descriptorPath[offset + index])
						)
					)
				);
			})
		)
	);
}

/**
 * Returns the prior scenes of the given scene, outermost first, followed by the scene itself. Returns an empty array
 * if a prior scene does not exist in the flow or the prior scenes form a cycle, because such a scene never matches.
 */
function withPriorScenes(flow: ApplicationModel.Flow, scene: ApplicationModel.Scene): ApplicationModel.Scene[] {
	const path = [scene];
	let current = scene;
	while (current.priorScene !== undefined) {
		const prior = flow.scenes.find(({ name }) => name === current.priorScene);
		if (prior === undefined || path.includes(prior)) {
			return [];
		}
		path.unshift(prior);
		current = prior;
	}
	return path;
}
