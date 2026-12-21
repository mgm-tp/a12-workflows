/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.utils.service.rpc

import com.mgmtp.a12.dataservices.rpc.JsonRpc2Response
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.client.RestClientException
import org.springframework.web.server.ResponseStatusException

private val logger = LoggerFactory.getLogger("com.mgmtp.a12.workflows.engine.internal.service.rpc.DataServicesRpcUtil")

fun tryRpcOrFail(request: () -> List<JsonRpc2Response>): List<JsonRpc2Response> {
    try {
        val response = request()
        logAndThrowIfAnyError(response)
        return response
    } catch (e: RestClientException) {
        logger.error("The document could not be created or modified due to following exception: ${e.message}")
        logger.error(e.stackTraceToString())
        throw e
    }
}

fun trySingleRpcOrFail(request: () -> JsonRpc2Response): JsonRpc2Response = tryRpcOrFail { listOf(request()) }.single()

private fun logAndThrowIfAnyError(response: List<JsonRpc2Response>) {
    var hasError = false
    val errors = mutableListOf<String>()
    response.filter { !it.isSuccess }.forEach {
        logger.debug("The document could not be created or modified due to exception in JSON RPC request: {}", it.error)
        errors.add(it.error.message)
        hasError = true
    }
    if (hasError) {
        throwBadRequest("The document could not be created or modified due to exception in JSON RPC request. Failed because : \n ${errors.joinToString(separator = "\n")}")
    }
}

fun throwBadRequest(message: String): Nothing = throw ResponseStatusException(HttpStatus.BAD_REQUEST, message)
