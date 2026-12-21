/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.utils.jaxb

import jakarta.xml.bind.ValidationEvent
import jakarta.xml.bind.ValidationEventLocator
import jakarta.xml.bind.util.ValidationEventCollector
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Validation handler for marshalling/unmarshalling of JAXB object. Collect all occurring events and log these to error logger.
 *
 *
 * Based on [ValidationEventCollector]. Call the getEvents method to retrieve all the reported errors
 * and warnings.
 *
 * @date $LastChangedDate: 2012-06-08 13:09:55 +0200 (Fr, 08. Jun 2012) $
 * @revision $LastChangedRevision: 423 $
 * @see ValidationEventCollector
 *
 * @see ValidationEvent
 *
 * @see ValidationEventLocator
 *
 * @since 1.0
 */
class JaxbValidationHandler : ValidationEventCollector() {

    private val logger: Logger = LoggerFactory.getLogger(JaxbValidationHandler::class.java)

    /**
     * Identifies xml document structure is valid or not.
     *
     * @return `true` if no errors or warning occurs during marshalling/unmarshalling.
     * `false/unmarshalling.` */
    val isValid: Boolean
        get() = !hasEvents()

    override fun handleEvent(event: ValidationEvent): Boolean {
        logger.error("JAXB parse error: " + event.message)
        return super.handleEvent(event)
    }

    override fun toString(): String {
        var result = ""
        for (i in events.indices) {
            val vi = events[i]
            if (i > 0) {
                result += "; "
            }
            result += """
     
     Event ${i + 1}> location=${formatLocation(vi.locator)}, msg=
            """.trimIndent() + vi
                .message
        }
        return result
    }

    private fun formatLocation(locator: ValidationEventLocator): String {
        var result = "{line:" + locator.lineNumber
        result += ", column:" + locator.columnNumber
        result += ", offset:" + locator.offset + "}"
        return result
    }
}
