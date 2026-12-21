/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.accessor

import com.mgmtp.a12.model.workflows.migration.bpmn.validation.BPMNModelValidator
import org.jdom2.Element
import org.jdom2.Namespace
import org.jdom2.Parent
import org.jdom2.filter.ElementFilter
import org.jdom2.xpath.XPathExpression
import org.jdom2.xpath.XPathFactory

/**
 * Utility for running XPath queries against a JDOM2 document using pre-registered namespaces.
 *
 * Construct instances via the [createForBPMN] factory method.
 */
class ElementQuery private constructor(private val queryRoot: Parent, private vararg val namespaces: Namespace) {

    companion object {
        /**
         * Creates an [ElementQuery] pre-configured with the BPMN 2.0 and Camunda extension namespaces.
         *
         * @param queryRoot the JDOM2 [Parent] node to query within
         * @return a new [ElementQuery] bound to [queryRoot]
         */
        @JvmStatic
        fun createForBPMN(queryRoot: Parent): ElementQuery = ElementQuery(
            queryRoot,
            Namespace.getNamespace("bpmn", BPMNModelValidator.NS_BPMN.uri),
            Namespace.getNamespace("camunda", BPMNModelValidator.NS_CAMUNDA.uri),
        )
    }

    /**
     * Select (multiple) elements, which are matched by the xpath.
     *
     * @param query the query
     * @return the list
     */
    fun byXpath(query: String): List<Element> = elementExpression(query).evaluate(queryRoot)

    private fun elementExpression(query: String): XPathExpression<Element> = XPathFactory.instance().compile(query, ElementFilter(), null, *namespaces)
}
