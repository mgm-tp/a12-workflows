/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.relationship

import com.mgmtp.a12.dataservices.relationship.spec.LinkDescriptor
import com.mgmtp.a12.workflows.engine.internal.delegates.api.DelegateBeanNames.RELINK_DOCUMENT_DELEGATE
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.DelegateParameters
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.createRelationshipRoleSpec
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.getDelegateStringInput
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.getOrFail
import com.mgmtp.a12.workflows.engine.internal.util.ProcessEngineVariableNames
import com.mgmtp.a12.workflows.shared.logging.utils.logDelegateExecutionComplete
import com.mgmtp.a12.workflows.shared.logging.utils.logDelegateExecutionStart
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.cibseven.bpm.engine.delegate.BpmnError
import org.cibseven.bpm.engine.delegate.DelegateExecution
import org.cibseven.bpm.engine.delegate.JavaDelegate
import org.springframework.stereotype.Component
import java.io.IOException

/** The link to replace ([linkRef]) and the descriptor of the link that replaces it. */
data class RelinkDocumentInfo(val linkRef: String, val linkDescriptor: LinkDescriptor)

/**
 * Service task delegate `${relinkDocumentDelegate}`: replaces an existing relationship link
 * with a link between other documents.
 *
 * All inputs are required (see [RelinkDocumentDelegateParameters]): `id` is the link to replace,
 * `relationshipModel` names the Relationship Model; `sourceRole`/`sourceDocRef` and
 * `targetRole`/`targetDocRef` bind a document to each role of the link.
 * The id of the resulting link is stored in the local variable `newLinkId`.
 *
 * A Data Services error, including a failed connection, fails the service task (incident);
 * see [LINKAGE_ERROR_ID].
 */
@Component(RELINK_DOCUMENT_DELEGATE)
class RelinkDocumentDelegate(private val relationshipLinkService: RelationshipLinkService) : JavaDelegate {

    private val delegateName = this::class.simpleName!!
    private val delegateInputs = RelinkDocumentDelegateParameters().inputs
    private val relationshipModelVar =
        RelinkDocumentDelegateParameters.InputVars.RELATIONSHIP_MODEL.label
    private val sourceRoleVar = RelinkDocumentDelegateParameters.InputVars.SOURCE_ROLE.label
    private val sourceDocRefVar = RelinkDocumentDelegateParameters.InputVars.SOURCE_DOC_REF.label
    private val targetRoleVar = RelinkDocumentDelegateParameters.InputVars.TARGET_ROLE.label
    private val targetDocRefVar = RelinkDocumentDelegateParameters.InputVars.TARGET_DOC_REF.label
    private val linkRefVar = RelinkDocumentDelegateParameters.InputVars.LINK_REF.label
    private val relationshipLinkIdOutputVariable = RelinkDocumentDelegateParameters.OutputVars.NEW_LINK_ID.label

    override fun execute(execution: DelegateExecution) {
        val relinkDocumentInfo = extractRelinkDocumentOperationVars(execution)
        logger().logDelegateExecutionStart(
            variables = mapOf(
                "relinkDocumentInformation" to relinkDocumentInfo.toString(),
            ),
        )

        try {
            val relationshipLinkId = relationshipLinkService.relinkDocument(relinkDocumentInfo)
            execution.setVariableLocal(relationshipLinkIdOutputVariable, relationshipLinkId)
            logger().logDelegateExecutionComplete(
                variables = mapOf(
                    "newRelationshipLinkId" to relationshipLinkId,
                ),
            )
        } catch (e: IOException) {
            execution.setVariableLocal(relationshipLinkIdOutputVariable, null)
            throw BpmnError(LINKAGE_ERROR_ID)
        }
    }

    private fun extractRelinkDocumentOperationVars(execution: DelegateExecution) = RelinkDocumentInfo(
        execution.getOrFail(linkRefVar, delegateName),
        LinkDescriptor(
            execution.getOrFail(relationshipModelVar, delegateName),
            listOf(
                createRelationshipRoleSpec(
                    getDelegateStringInput(
                        execution,
                        delegateName,
                        sourceDocRefVar,
                        delegateInputs[targetDocRefVar],
                    ),
                    getDelegateStringInput(
                        execution,
                        delegateName,
                        sourceRoleVar,
                        delegateInputs[targetDocRefVar],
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
        ).also { logger().debug(it.toString()) },
    )
}

/**
 * Inputs and outputs of [RelinkDocumentDelegate]; all inputs are required, output `newLinkId`.
 * The link to replace is passed as input `id` ([InputVars.LINK_REF]).
 */
class RelinkDocumentDelegateParameters :
    DelegateParameters(
        inputs = mapOf(
            InputVars.LINK_REF.label to true,
            InputVars.RELATIONSHIP_MODEL.label to true,
            InputVars.SOURCE_ROLE.label to true,
            InputVars.SOURCE_DOC_REF.label to true,
            InputVars.TARGET_ROLE.label to true,
            InputVars.TARGET_DOC_REF.label to true,
        ),
        outputs = listOf(OutputVars.NEW_LINK_ID.label),
    ) {
    enum class InputVars(val label: String) {
        LINK_REF("id"),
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
