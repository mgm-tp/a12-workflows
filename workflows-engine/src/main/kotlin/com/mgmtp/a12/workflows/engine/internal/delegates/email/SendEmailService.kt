/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.email

import com.mgmtp.a12.workflows.shared.logging.utils.logger
import io.vertx.ext.mail.MailClient
import io.vertx.ext.mail.MailMessage
import org.springframework.beans.factory.annotation.Value

/** Failure reported by the mail client while sending an email. */
data class MailClientException(val errorMessage: String) : RuntimeException(errorMessage)

/**
 * Builds and sends plain-text emails for [SendEmailDelegate]. The sender address comes from
 * `mgmtp.a12.workflows.engine.delegates.email.from`.
 */
class EmailSender {

    @Value("\${mgmtp.a12.workflows.engine.delegates.email.from}")
    private lateinit var emailFrom: String

    fun sendEmail(mailClient: MailClient, recipients: String, theSubject: String, message: String, theCc: String = "") {
        val mailMessage = MailMessage().apply {
            from = emailFrom
            to = recipients.parseRecipients()
            subject = theSubject
            text = message
            if (theCc.isNotEmpty()) {
                cc = theCc.parseRecipients()
            }
        }

        logger().info("Attempting to send notification email.")
        logger().debug("Attempting to send email to $recipients...")

        mailClient.sendMail(mailMessage) { result ->
            if (result.succeeded()) {
                logger().info("Notification email is sent.")
                logger().debug("Notification email sent to $recipients and the Cc $theCc")
            } else {
                logger().warn("Could not send notification email.")
                logger().debug("Could not send email to $recipients")
                throw MailClientException("Could not send email to $recipients: ${result.cause()}")
            }
        }
    }

    private fun String.parseRecipients(): List<String> = this
        .split(",")
        .map { it.trim() }
}
