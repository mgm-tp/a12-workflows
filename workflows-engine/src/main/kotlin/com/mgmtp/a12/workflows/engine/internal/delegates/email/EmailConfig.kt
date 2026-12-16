/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.email

import com.mgmtp.a12.workflows.engine.internal.delegates.api.DelegateBeanNames
import io.vertx.core.Vertx
import io.vertx.ext.mail.LoginOption
import io.vertx.ext.mail.MailClient
import io.vertx.ext.mail.MailConfig
import io.vertx.ext.mail.StartTLSOptions
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Registers [SendEmailDelegate] (`sendEmailDelegate`) and its Vert.x mail client when
 * `mgmtp.a12.workflows.engine.delegates.email.host` is set. Without that property the engine has
 * no email delegate, and a model using `${sendEmailDelegate}` fails when the task runs.
 */
@Configuration
@ConditionalOnProperty(name = ["mgmtp.a12.workflows.engine.delegates.email.host"])
class MailConfiguration {

    @Bean(DelegateBeanNames.SEND_EMAIL_DELEGATE)
    fun sendEmailDelegate(emailSender: EmailSender, mailClient: MailClient) = SendEmailDelegate(emailSender, mailClient)

    @Bean
    fun emailSender(): EmailSender = EmailSender()

    @Bean
    fun mailClient(emailConfig: EmailConfig): MailClient = MailClient.create(
        Vertx.vertx(),
        MailConfig().apply {
            hostname = emailConfig.host
            port = emailConfig.port
            login = if (emailConfig.login.enabled) LoginOption.REQUIRED else LoginOption.DISABLED
            starttls = if (emailConfig.startTls.enabled) StartTLSOptions.REQUIRED else StartTLSOptions.DISABLED
            username = emailConfig.user
            password = emailConfig.password
            keepAliveTimeout = emailConfig.keepAliveTimeout
        },
    )
}

/**
 * Mail server settings for [SendEmailDelegate], bound from
 * `mgmtp.a12.workflows.engine.delegates.email.*` (environment variables
 * `MGMTP_A12_WORKFLOWS_ENGINE_DELEGATES_EMAIL_*`). Active only when `host` is set; then all
 * properties below are required. The sender address, `…email.from`, is read by [EmailSender].
 *
 * @property host SMTP server host name.
 * @property port SMTP server port.
 * @property user user name for SMTP authentication.
 * @property password password for SMTP authentication.
 * @property startTls `start-tls.enabled`: `true` requires STARTTLS, `false` disables it.
 * @property login `login.enabled`: `true` requires SMTP authentication, `false` disables it.
 * @property keepAliveTimeout seconds an idle pooled connection to the server is kept open.
 */
@ConfigurationProperties(prefix = "mgmtp.a12.workflows.engine.delegates.email")
// Could not find a nicer way to have these optional so the condition is repeated here
@ConditionalOnProperty(name = ["mgmtp.a12.workflows.engine.delegates.email.host"])
class EmailConfig(
    val host: String,
    val port: Int,
    val user: String,
    val password: String,
    val startTls: StartTls,
    val login: Login,
    val keepAliveTimeout: Int,
)

/** STARTTLS switch of [EmailConfig]: `true` requires STARTTLS, `false` disables it. */
data class StartTls(val enabled: Boolean)

/** Authentication switch of [EmailConfig]: `true` requires SMTP login, `false` disables it. */
data class Login(val enabled: Boolean)
