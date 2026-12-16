/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.config

import com.mgmtp.a12.model.workflows.migration.config.types.MigrationConfig
import com.mgmtp.a12.model.workflows.migration.config.types.ObjectFactory
import com.mgmtp.a12.model.workflows.migration.exception.JaxbAccessException
import com.mgmtp.a12.model.workflows.migration.utils.jaxb.JaxbSerializer

internal class MigratorConfigJaxbSerializer : JaxbSerializer() {

    override fun getJaxbContextPath(): String = ObjectFactory::class.java.getPackage().name

    /**
     * Converts XML string to configuration.
     *
     * @param migrationConfigXML Configuration xml document as String
     * @return configuration instance created from String
     * @throws JaxbAccessException If an error exists during JAXB transformation
     */
    @Throws(JaxbAccessException::class)
    fun fromXml(migrationConfigXML: String): MigrationConfig = deserialize(migrationConfigXML) as MigrationConfig

    /**
     * Converts Configuration to xml String. Convenience method.
     *
     * @param migrationConfig MigrationConfig to convert. Must not be `null`.
     * @return String representation of Configuration xml document
     * @throws JaxbAccessException If an error exists during JAXB transformation
     */
    @Throws(JaxbAccessException::class)
    fun toXml(migrationConfig: MigrationConfig): String = serialize(migrationConfig)
}
