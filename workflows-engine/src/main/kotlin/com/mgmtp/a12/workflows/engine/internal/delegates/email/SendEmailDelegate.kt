/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.email

import com.mgmtp.a12.workflows.engine.internal.delegates.shared.DelegateParameters
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.getDelegateStringInput
import com.mgmtp.a12.workflows.engine.internal.delegates.shared.getOrFail
import com.mgmtp.a12.workflows.engine.internal.util.getVariableAsStringOrEmpty
import com.mgmtp.a12.workflows.shared.logging.utils.logDelegateExecutionComplete
import com.mgmtp.a12.workflows.shared.logging.utils.logDelegateExecutionStart
import com.mgmtp.a12.workflows.shared.logging.utils.logger
import io.vertx.ext.mail.MailClient
import org.cibseven.bpm.engine.delegate.BpmnError
import org.cibseven.bpm.engine.delegate.DelegateExecution
import org.cibseven.bpm.engine.delegate.JavaDelegate

/** BPMN error code [SendEmailDelegate] raises when [EmailSender] fails with a [MailClientException]. */
const val SEND_EMAIL_ERROR_ID = "SendEmailError"

/**
 * Service task delegate `${sendEmailDelegate}`: sends a plain-text email.
 *
 * Only available when the mail server is configured (see [EmailConfig]); the bean is created by
 * [MailConfiguration], not by component scanning.
 *
 * Inputs (see [SendEmailDelegateParameters]): `recipients` and `cc` are comma-separated address
 * lists, `cc` is optional; `subject` and `message` are required. If `recipients` is empty, the
 * process variable `emailAddress` is used instead.
 *
 * Sending is asynchronous: the delegate hands the message to the mail client and completes. A
 * delivery failure the mail client reports afterwards is logged by [EmailSender] and does not
 * reach the process; [SEND_EMAIL_ERROR_ID] is raised only if [EmailSender] fails while the
 * delegate is still running.
 */
class SendEmailDelegate(
    private var sender: EmailSender,
    private var mailClient: MailClient,
) : JavaDelegate {

    private val delegateName = this::class.simpleName!!
    private val delegateInputs = SendEmailDelegateParameters().inputs
    private val recipientsVar = SendEmailDelegateParameters.InputVars.RECIPIENTS.label
    private val subjectVar = SendEmailDelegateParameters.InputVars.SUBJECT.label
    private val messageVar = SendEmailDelegateParameters.InputVars.MESSAGE.label
    private val ccVar = SendEmailDelegateParameters.InputVars.CC.label

    override fun execute(execution: DelegateExecution) {
        logger().logDelegateExecutionStart()

        val recipients = getRecipients(execution)
        val subject = getDelegateStringInput(
            execution,
            delegateName,
            subjectVar,
            delegateInputs[subjectVar],
        )
        val message = getDelegateStringInput(
            execution,
            delegateName,
            messageVar,
            delegateInputs[messageVar],
        )
        val cc = getDelegateStringInput(
            execution,
            delegateName,
            ccVar,
            delegateInputs[ccVar],
        )

        try {
            sender.sendEmail(mailClient, recipients, subject, message, cc)
            logger().logDelegateExecutionComplete()
        } catch (e: MailClientException) {
            throw BpmnError(SEND_EMAIL_ERROR_ID)
        }
    }

    private fun getRecipients(execution: DelegateExecution) = execution
        .getVariableAsStringOrEmpty(recipientsVar)
        .ifEmpty { execution.getOrFail("emailAddress", delegateName) }
}

/** Inputs of [SendEmailDelegate]: required `recipients`, `subject`, `message`; optional `cc`. */
class SendEmailDelegateParameters :
    DelegateParameters(
        mapOf(
            InputVars.RECIPIENTS.label to true,
            InputVars.SUBJECT.label to true,
            InputVars.MESSAGE.label to true,
            InputVars.CC.label to false,
        ),
    ) {
    enum class InputVars(val label: String) {
        RECIPIENTS("recipients"),
        SUBJECT("subject"),
        MESSAGE("message"),
        CC("cc"),
    }
}
