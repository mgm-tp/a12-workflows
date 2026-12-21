/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.exception

import com.fasterxml.jackson.databind.JsonNode
import com.mgmtp.a12.dataservices.document.DocumentReference

data class WorkflowsRpcException(
    override val cause: Exception,
    val operationId: String,
    val processDefinition: String? = null,
    val docRef: DocumentReference? = null,
    val documentNode: JsonNode? = null,
) : Exception(cause)
