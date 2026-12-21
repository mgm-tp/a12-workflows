/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.bpmn.validation

import com.mgmtp.a12.model.workflows.migration.accessor.ElementQuery
import com.mgmtp.a12.model.workflows.migration.exception.MigrationException
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationError
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationErrorType
import com.mgmtp.a12.model.workflows.migration.validation.ModelValidator
import org.jdom2.Document
import org.jdom2.Namespace

class BPMNModelValidator : ModelValidator {

    companion object {
        val NS_BPMN: Namespace = Namespace.getNamespace("http://www.omg.org/spec/BPMN/20100524/MODEL")
        val NS_CAMUNDA: Namespace = Namespace.getNamespace("http://camunda.org/schema/1.0/bpmn")
    }

    override fun validate(modelDocument: Document?, modelVersion: String?) {
        if (modelVersion == "9.0.0") {
            checkFormKeyExists(modelDocument)
        }
    }

    @Throws(MigrationException::class)
    private fun checkFormKeyExists(modelDocument: Document?) {
        val query = ElementQuery.createForBPMN(modelDocument?.rootElement!!)
        val userTasks = query.byXpath("//bpmn:userTask")
        val failingElements = mutableListOf<String>()
        userTasks.forEach {
            val formKey = it.getAttribute("formKey", NS_CAMUNDA)
            if (formKey == null) failingElements.add(it.getAttribute("id").value)
        }
        if (failingElements.isNotEmpty()) {
            throw MigrationException(
                MigrationError(
                    MigrationErrorType.MODEL_CONTENT_NOT_SUPPORTED,
                    failingElements.toString(),
                    "The model is not a valid A12 bpmn model. Model Version 9.0.0 requires that formKey is set for every user task.",
                ),
            )
        }
    }
}
