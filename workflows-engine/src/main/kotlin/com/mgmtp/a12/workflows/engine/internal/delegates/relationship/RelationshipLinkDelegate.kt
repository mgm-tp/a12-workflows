/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.relationship

import com.mgmtp.a12.dataservices.relationship.spec.LinkDescriptor
import com.mgmtp.a12.workflows.engine.internal.delegates.api.DelegateBeanNames.CREATE_LINK_DELEGATE
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.DelegateParameters
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.createRelationshipRoleSpec
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.getDelegateStringInput
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.getOrFail
import com.mgmtp.a12.workflows.engine.internal.util.ProcessEngineVariableNames
import com.mgmtp.a12.workflows.shared.logging.utils.logDelegateExecutionStart
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.cibseven.bpm.engine.delegate.BpmnError
import org.cibseven.bpm.engine.delegate.DelegateExecution
import org.cibseven.bpm.engine.delegate.JavaDelegate
import org.springframework.stereotype.Component
import java.io.IOException

/**
 * BPMN error code the relationship delegates raise when the link service throws an
 * `IOException`.
 *
 * A failed connection to Data Services does not raise it: the Data Services client reports
 * I/O failures as Spring `RestClientException`, which fails the service task (incident).
 */
const val LINKAGE_ERROR_ID = "RelationshipLinkageError"

/**
 * BPMN error code [RelationshipLinkDelegate] raises when the new link would exceed the upper
 * bound of a role defined in the Relationship Model.
 */
const val LIMIT_REACHED_ID = "LinkLimitReachedError"

/**
 * Service task delegate `${createRelationshipLinkDelegate}`: links two documents in
 * Data Services.
 *
 * All inputs are required (see [RelationshipLinkDelegateParameters]): `relationshipModel` names the Relationship Model; `sourceRole`/`sourceDocRef` and
 * `targetRole`/`targetDocRef` bind a document to each role of the link.
 * The id of the new link is stored in the local variable `newLinkId`.
 *
 * Raises the BPMN error [LIMIT_REACHED_ID] when a role's upper bound would be exceeded;
 * `newLinkId` is then `null`. Any other Data Services error, including a failed connection,
 * fails the service task (incident); see [LINKAGE_ERROR_ID].
 */
@Component(CREATE_LINK_DELEGATE)
class RelationshipLinkDelegate(private val relationshipLinkService: RelationshipLinkService) : JavaDelegate {

    private val delegateName = this::class.simpleName!!
    private val delegateInputs = RelationshipLinkDelegateParameters().inputs
    private val relationshipModelVar =
        RelationshipLinkDelegateParameters.InputVars.RELATIONSHIP_MODEL.label
    private val sourceRoleVar = RelationshipLinkDelegateParameters.InputVars.SOURCE_ROLE.label
    private val sourceDocRefVar = RelationshipLinkDelegateParameters.InputVars.SOURCE_DOC_REF.label
    private val targetRoleVar = RelationshipLinkDelegateParameters.InputVars.TARGET_ROLE.label
    private val targetDocRefVar = RelationshipLinkDelegateParameters.InputVars.TARGET_DOC_REF.label
    private val relationshipLinkIdOutputVariable = RelationshipLinkDelegateParameters.OutputVars.NEW_LINK_ID.label

    override fun execute(execution: DelegateExecution) {
        val linkDescriptor = extractLinkDescriptor(execution)

        logger().logDelegateExecutionStart(
            variables = mapOf(
                "linkDescriptor" to linkDescriptor.toString(),
            ),
        )

        try {
            val relationshipLinkId = relationshipLinkService.createLink(linkDescriptor)
            execution.setVariableLocal(relationshipLinkIdOutputVariable, relationshipLinkId)
            logger().debug("Successfully created link [relationshipLinkId=$relationshipLinkId]")
        } catch (e: LinkLimitReachedException) {
            execution.setVariableLocal(relationshipLinkIdOutputVariable, null)
            throw BpmnError(LIMIT_REACHED_ID, e.errorMessage.ifEmpty { "Link limit reached" })
        } catch (e: IOException) {
            execution.setVariableLocal(relationshipLinkIdOutputVariable, null)
            throw BpmnError(LINKAGE_ERROR_ID)
        }
    }

    private fun extractLinkDescriptor(execution: DelegateExecution) = LinkDescriptor(
        execution.getOrFail(relationshipModelVar, delegateName),
        listOf(
            createRelationshipRoleSpec(
                getDelegateStringInput(
                    execution,
                    delegateName,
                    sourceDocRefVar,
                    delegateInputs[sourceDocRefVar],
                ),
                getDelegateStringInput(
                    execution,
                    delegateName,
                    sourceRoleVar,
                    delegateInputs[sourceRoleVar],
                ),
            ),
            createRelationshipRoleSpec(
                getDelegateStringInput(
                    execution,
                    delegateName,
                    targetDocRefVar,
                    delegateInputs[targetDocRefVar],
                ),
                getDelegateStringInput(
                    execution,
                    delegateName,
                    targetRoleVar,
                    delegateInputs[targetRoleVar],
                ),
            ),
        ),
    ).also { logger().debug(it.toString()) }
}

/** Inputs and outputs of [RelationshipLinkDelegate]; all inputs are required, output `newLinkId`. */
class RelationshipLinkDelegateParameters :
    DelegateParameters(
        inputs = mapOf(
            InputVars.RELATIONSHIP_MODEL.label to true,
            InputVars.SOURCE_ROLE.label to true,
            InputVars.SOURCE_DOC_REF.label to true,
            InputVars.TARGET_ROLE.label to true,
            InputVars.TARGET_DOC_REF.label to true,
        ),
        outputs = listOf(OutputVars.NEW_LINK_ID.label),
    ) {
    enum class InputVars(val label: String) {
        RELATIONSHIP_MODEL("relationshipModel"),
        SOURCE_ROLE("sourceRole"),
        SOURCE_DOC_REF("sourceDocRef"),
        TARGET_ROLE("targetRole"),
        TARGET_DOC_REF("targetDocRef"),
    }
    enum class OutputVars(val label: String) {
        NEW_LINK_ID(ProcessEngineVariableNames.NEW_LINK_ID_VARIABLE),
    }
}
