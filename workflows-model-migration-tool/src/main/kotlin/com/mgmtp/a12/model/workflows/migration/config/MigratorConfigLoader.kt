/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.config

import com.mgmtp.a12.model.workflows.migration.config.types.MigrationConfig
import com.mgmtp.a12.model.workflows.migration.exception.MigrationException
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationError
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationErrorType
import org.apache.commons.io.IOUtils
import org.apache.commons.lang3.Validate
import java.io.InputStream
import java.nio.charset.StandardCharsets

class MigratorConfigLoader {

    private val jaxbSerializer = MigratorConfigJaxbSerializer()

    /**
     * Load migration config.
     *
     * @param config the config. Must not be `NULL`!
     * @return the migration config
     */
    fun load(config: InputStream): MigrationConfig {
        val configXML = runCatching {
            IOUtils.toString(config, StandardCharsets.UTF_8)
        }.getOrElse {
            throw MigrationException(
                MigrationError(MigrationErrorType.CONFIG_FILE_NOT_READABLE, message = it.message!!),
            )
        }

        return try {
            Validate.validState(configXML != null)
            jaxbSerializer.fromXml(configXML)
        } catch (e: Exception) {
            throw MigrationException(
                MigrationError(MigrationErrorType.CONFIG_FILE_INVALID_XML, message = "Cannot parse XML contents: ${e.message}"),
            )
        }
    }
}
