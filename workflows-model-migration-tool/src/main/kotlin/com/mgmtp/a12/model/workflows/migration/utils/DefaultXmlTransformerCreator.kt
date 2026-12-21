/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.utils

import javax.xml.transform.OutputKeys
import javax.xml.transform.Transformer
import javax.xml.transform.TransformerConfigurationException
import javax.xml.transform.TransformerFactory

/**
 * Provides a default [Transformer] which sets the following properties<br></br>
 *
 *  * Encoding: UTF-8
 *  * XML declaration: yes
 *  * Indentation by: 4 spaces
 *
 *
 */
object DefaultXmlTransformerCreator {

    @Throws(TransformerConfigurationException::class)
    fun create(): Transformer = TransformerFactory.newInstance().newTransformer().apply {
        setOutputProperty(OutputKeys.METHOD, "xml")
        setOutputProperty(OutputKeys.ENCODING, "UTF-8")
        setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no")
        setOutputProperty(OutputKeys.DOCTYPE_PUBLIC, "yes")
        setOutputProperty(OutputKeys.INDENT, "yes")
        setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2")
    }
}
