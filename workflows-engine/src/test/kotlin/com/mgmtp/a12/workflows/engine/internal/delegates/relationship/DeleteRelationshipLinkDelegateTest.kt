/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.relationship

import com.mgmtp.a12.workflows.engine.internal.data.LinkTestData
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContainIgnoringCase
import io.mockk.*
import org.cibseven.bpm.engine.delegate.BpmnError
import org.cibseven.bpm.engine.delegate.DelegateExecution
import org.junit.jupiter.api.*
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.io.IOException
import java.util.stream.Stream

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
private class DeleteRelationshipLinkDelegateTest {

    val expectedError = "Error trying to read required inputs for DeleteRelationshipLinkDelegate."
    val mockkRelationshipLinkService: RelationshipLinkService = mockk()
    lateinit var deleteRelationshipLinkDelegate: DeleteRelationshipLinkDelegate
    lateinit var mockkExecution: DelegateExecution
    val relationshipModelVar =
        DeleteRelationshipLinkDelegateParameters.InputVars.RELATIONSHIP_MODEL.label
    val sourceRoleVar =
        DeleteRelationshipLinkDelegateParameters.InputVars.SOURCE_ROLE.label
    val sourceDocRefVar =
        DeleteRelationshipLinkDelegateParameters.InputVars.SOURCE_DOC_REF.label
    val targetRoleVar =
        DeleteRelationshipLinkDelegateParameters.InputVars.TARGET_ROLE.label
    val targetDocRefVar =
        DeleteRelationshipLinkDelegateParameters.InputVars.TARGET_DOC_REF.label
    val linkId = DeleteRelationshipLinkDelegateParameters.InputVars.ID.label

    @BeforeEach
    fun setup() {
        deleteRelationshipLinkDelegate = DeleteRelationshipLinkDelegate(mockkRelationshipLinkService)
        mockkExecution = mockk()
        every { mockkRelationshipLinkService.deleteLink(any()) } just Runs
    }

    @AfterEach
    fun clear() {
        clearAllMocks(currentThreadOnly = true)
    }

    fun initializeExecution(createRelationshipDelegateParams: () -> Stream<Arguments>) {
        // Avoid MockkException if it is tried to get a variable that is not defined inside createRelationshipDelegateParams function.
        every { mockkExecution.getVariable(any()) } answers { null }

        for (parameter in createRelationshipDelegateParams()) {
            val name: String = parameter.get()[0].toString()
            val value: String = parameter.get()[1].toString()

            every { mockkExecution.getVariable(name) } answers { value }
        }
    }

    @ParameterizedTest
    @MethodSource("createParamsForDeleteRelationshipDelegateWithoutDocRef")
    fun `should fail if one of the parameters is not set`(input: String, value: String) {
        // given
        initializeExecution { createParamsForDeleteRelationshipDelegateWithDocRef() }
        every { mockkExecution.getVariable(input) } answers { null }

        // when/then
        val exception = shouldThrow<IllegalArgumentException> { deleteRelationshipLinkDelegate.execute(mockkExecution) }
        exception.message!! shouldBe expectedError
    }

    @Test
    fun `should fail if docRef is not set`() {
        // given
        initializeExecution { createParamsForDeleteRelationshipDelegateWithoutDocRef() }

        // when/then
        val exception = shouldThrow<IllegalArgumentException> { deleteRelationshipLinkDelegate.execute(mockkExecution) }
        exception.message shouldContainIgnoringCase "error trying to read required inputs for"
    }

    @Test
    fun `should pass when all necessary parameters with docRef is set`() {
        // given
        initializeExecution { createParamsForDeleteRelationshipDelegateWithDocRef() }

        // when/then
        shouldNotThrowAny { deleteRelationshipLinkDelegate.execute(mockkExecution) }
        verify(exactly = 1) { mockkRelationshipLinkService.deleteLink(any()) }
    }

    @Test
    fun `should throw Bpmn Error if relationship link request fails`() {
        // given
        initializeExecution { createParamsForDeleteRelationshipDelegateWithDocRef() }
        every { mockkRelationshipLinkService.deleteLink(any()) } throws (IOException())

        // when/then
        val thrown = shouldThrow<BpmnError> { deleteRelationshipLinkDelegate.execute(mockkExecution) }
        thrown.errorCode shouldBe LINKAGE_ERROR_ID
    }

    /*
     * Initializers
     * */

    fun createParamsForDeleteRelationshipDelegateWithDocRef(): Stream<Arguments> = Stream.of(
        Arguments.of(relationshipModelVar, LinkTestData.RELATIONSHIP_MODEL),
        Arguments.of(sourceDocRefVar, LinkTestData.SOURCE_DOC_REF),
        Arguments.of(targetDocRefVar, LinkTestData.TARGET_DOC_REF),
        Arguments.of(sourceRoleVar, LinkTestData.SOURCE_ROLE),
        Arguments.of(targetRoleVar, LinkTestData.TARGET_ROLE),
        Arguments.of(linkId, LinkTestData.LINK_ID),
    )

    fun createParamsForDeleteRelationshipDelegateWithoutDocRef(): Stream<Arguments> = Stream.of(
        Arguments.of(relationshipModelVar, LinkTestData.RELATIONSHIP_MODEL),
        Arguments.of(sourceRoleVar, LinkTestData.SOURCE_ROLE),
        Arguments.of(targetRoleVar, LinkTestData.TARGET_ROLE),
        Arguments.of(linkId, LinkTestData.LINK_ID),
    )
}
