/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.bpmn.steps

import com.mgmtp.a12.model.workflows.migration.accessor.ElementQuery
import com.mgmtp.a12.model.workflows.migration.config.types.MigrationStepConfigType
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationLogger
import com.mgmtp.a12.model.workflows.migration.step.BaseMigrationStep
import org.jdom2.Document
import org.jdom2.Element
import org.jdom2.Namespace

class RefactorSetStatusDelegateStep(stepConfigType: MigrationStepConfigType) : BaseMigrationStep(stepConfigType) {

    companion object {
        const val OLD_VALUE_BEAN_NAME = "setDocumentFieldDelegate"
        const val NEW_VALUE_BEAN_NAME = "setStatusDelegate"
        const val ENABLED_INPUT_PARAMETER = "isValidationEnabled"
        const val SKIPPED_MESSAGE =
            "Skipped : The model doesn't use the service SetDocumentFieldDelegate. No need for a migration!"
        const val ATTRIBUT_MODEL_TEMPLATE = "modelerTemplate"
        const val ATTRIBUT_DELEGATE_EXPRESSION = "delegateExpression"
        const val SERVICE_XPATH_LOCATION = "//bpmn:serviceTask"
        const val INPUT_PARAMETERS_XPATH_LOCATION =
            "//bpmn:extensionElements/camunda:inputOutput/camunda:inputParameter"
        val ATTRIBUTS_NAMESPACE: Namespace = Namespace.getNamespace("camunda", "http://camunda.org/schema/1.0/bpmn")
    }

    override fun execute(document: Document, migrationLogger: MigrationLogger) {
        val servicesWithSetDocumentFieldDelegate = getServicesWhereSetDocumentFieldDelegateIsUsed(document)
        if (checkValidVersion(sourceModelVersion) && servicesWithSetDocumentFieldDelegate.isNotEmpty()) {
            ElementQuery.createForBPMN(document.getRootElement())
                .byXpath(SERVICE_XPATH_LOCATION)
                .forEach { serviceDelegate: Element ->
                    val modelTemplate = serviceDelegate.getAttribute(
                        ATTRIBUT_MODEL_TEMPLATE,
                        ATTRIBUTS_NAMESPACE,
                    )
                    if (modelTemplate != null && modelTemplate.value.contains(OLD_VALUE_BEAN_NAME)) {
                        modelTemplate.setValue(replaceSetDocumentFieldDelegateString(modelTemplate.value))
                    }
                    val delegateExpression =
                        serviceDelegate.getAttribute(ATTRIBUT_DELEGATE_EXPRESSION, ATTRIBUTS_NAMESPACE)
                    if (delegateExpression != null && delegateExpression.value.contains(OLD_VALUE_BEAN_NAME)) {
                        delegateExpression.setValue(replaceSetDocumentFieldDelegateString(delegateExpression.value))
                    }
                    removeEnabledParameterIfExists(serviceDelegate)
                }
        } else {
            println(String.format(SKIPPED_MESSAGE))
        }
    }

    fun checkValidVersion(modelVersion: String): Boolean = modelVersion.matches("10\\.[0-9]+\\.[0-9]+".toRegex())

    fun getServicesWhereSetDocumentFieldDelegateIsUsed(document: Document): List<Element> = ElementQuery.createForBPMN(document.getRootElement())
        .byXpath(SERVICE_XPATH_LOCATION)
        .stream().filter { serviceDelegate: Element ->
            val modelTemplate = serviceDelegate.getAttribute(ATTRIBUT_MODEL_TEMPLATE, ATTRIBUTS_NAMESPACE)
            val delegateExpression = serviceDelegate.getAttribute(ATTRIBUT_DELEGATE_EXPRESSION, ATTRIBUTS_NAMESPACE)
            val modelTemplateExist = modelTemplate != null && modelTemplate.value.contains(OLD_VALUE_BEAN_NAME)
            val delegateExpressionExist =
                delegateExpression != null && delegateExpression.value.contains(OLD_VALUE_BEAN_NAME)
            modelTemplateExist || delegateExpressionExist
        }.toList()

    private fun removeEnabledParameterIfExists(element: Element) {
        val query = ElementQuery.createForBPMN(element)
        val inputParameters = query.byXpath(INPUT_PARAMETERS_XPATH_LOCATION)
        inputParameters.forEach {
            val attribute = it.getAttribute("name")
            if (attribute != null && attribute.value == ENABLED_INPUT_PARAMETER) {
                it.parent.removeContent(it)
            }
        }
    }

    private fun replaceSetDocumentFieldDelegateString(value: String): String = value.replace(OLD_VALUE_BEAN_NAME, NEW_VALUE_BEAN_NAME)
}
