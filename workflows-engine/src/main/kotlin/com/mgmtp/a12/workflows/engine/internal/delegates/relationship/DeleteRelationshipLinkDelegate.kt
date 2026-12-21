/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.relationship

import com.mgmtp.a12.dataservices.relationship.spec.LinkDescriptor
import com.mgmtp.a12.dataservices.relationship.spec.RelationshipLinkSpec
import com.mgmtp.a12.workflows.engine.internal.delegates.api.DelegateBeanNames
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.DelegateParameters
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.createRelationshipRoleSpec
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.getDelegateStringInput
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.getOrFail
import com.mgmtp.a12.workflows.shared.logging.utils.logDelegateExecutionComplete
import com.mgmtp.a12.workflows.shared.logging.utils.logDelegateExecutionStart
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import org.cibseven.bpm.engine.delegate.BpmnError
import org.cibseven.bpm.engine.delegate.DelegateExecution
import org.cibseven.bpm.engine.delegate.JavaDelegate
import org.springframework.stereotype.Component
import java.io.IOException

/**
 * Service task delegate `${deleteRelationshipLinkDelegate}`: deletes a relationship link in
 * Data Services.
 *
 * All inputs are required (see [DeleteRelationshipLinkDelegateParameters]): `id` is the link to
 * delete, `relationshipModel` names the Relationship Model; `sourceRole`/`sourceDocRef` and
 * `targetRole`/`targetDocRef` bind a document to each role of the link.
 *
 * A Data Services error, including a failed connection, fails the service task (incident);
 * see [LINKAGE_ERROR_ID].
 */
@Component(DelegateBeanNames.DELETE_LINK_DELEGATE)
class DeleteRelationshipLinkDelegate(private val relationshipLinkService: RelationshipLinkService) : JavaDelegate {

    private val delegateName = this::class.simpleName!!
    private val delegateInputs = DeleteRelationshipLinkDelegateParameters().inputs
    private val relationshipModelVar =
        DeleteRelationshipLinkDelegateParameters.InputVars.RELATIONSHIP_MODEL.label
    private val sourceRoleVar =
        DeleteRelationshipLinkDelegateParameters.InputVars.SOURCE_ROLE.label
    private val sourceDocRefVar =
        DeleteRelationshipLinkDelegateParameters.InputVars.SOURCE_DOC_REF.label
    private val targetRoleVar =
        DeleteRelationshipLinkDelegateParameters.InputVars.TARGET_ROLE.label
    private val targetDocRefVar =
        DeleteRelationshipLinkDelegateParameters.InputVars.TARGET_DOC_REF.label
    private val id = DeleteRelationshipLinkDelegateParameters.InputVars.ID.label

    override fun execute(execution: DelegateExecution) {
        val relationshipLinkSpec = extractRelationshipLinkSpec(execution)
        logger().logDelegateExecutionStart(
            variables = mapOf(
                "relationshipLinkSpec" to relationshipLinkSpec.toString(),
            ),
        )
        try {
            relationshipLinkService.deleteLink(relationshipLinkSpec)
        } catch (e: IOException) {
            throw BpmnError(LINKAGE_ERROR_ID)
        }
        logger().logDelegateExecutionComplete()
    }

    private fun extractRelationshipLinkSpec(execution: DelegateExecution) = RelationshipLinkSpec(
        LinkDescriptor(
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
        ),
        execution.getOrFail(id, delegateName),
    ).also { logger().debug(it.toString()) }
}

/** Inputs of [DeleteRelationshipLinkDelegate]; all are required, no output variable. */
class DeleteRelationshipLinkDelegateParameters :
    DelegateParameters(
        mapOf(
            InputVars.RELATIONSHIP_MODEL.label to true,
            InputVars.SOURCE_ROLE.label to true,
            InputVars.SOURCE_DOC_REF.label to true,
            InputVars.TARGET_ROLE.label to true,
            InputVars.TARGET_DOC_REF.label to true,
            InputVars.ID.label to true,
        ),
    ) {
    enum class InputVars(val label: String) {
        RELATIONSHIP_MODEL("relationshipModel"),
        SOURCE_ROLE("sourceRole"),
        SOURCE_DOC_REF("sourceDocRef"),
        TARGET_ROLE("targetRole"),
        TARGET_DOC_REF("targetDocRef"),
        ID("id"),
    }
}
