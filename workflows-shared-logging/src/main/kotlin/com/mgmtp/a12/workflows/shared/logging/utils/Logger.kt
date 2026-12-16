/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.shared.logging.utils

import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Returns a [Logger] for the receiver class, stripping the Kotlin companion object suffix.
 *
 * The SLF4J [LoggerFactory] caches loggers by name internally, so callers do not need to
 * store the returned instance as a field.
 */
inline fun <reified R : Any> R.logger(): Logger = LoggerFactory.getLogger(this::class.java.name.substringBefore("\$Companion"))

/**
 * Formats a map of process variables into a human-readable string for log output.
 *
 * Returns an empty string when [variables] is empty, or a space-prefixed bracketed list of
 * `key=value` pairs otherwise.
 *
 * @param variables map of variable names to their values
 * @return formatted variable string, or `""` when the map is empty
 */
fun getVariablesAsString(variables: Map<Any, Any>): String = if (variables.isNotEmpty()) {
    " [ ${variables.map { "${it.key}=${it.value}" }.joinToString()} ]"
} else {
    ""
}

/**
 * Logs an INFO-level message indicating the start of a BPMN delegate execution.
 *
 * @param message custom message to log; defaults to `"Starting delegate execution"`
 * @param variables optional map of process variables to include in the log output
 */
fun Logger.logDelegateExecutionStart(
    message: String = "Starting delegate execution",
    variables: Map<Any, Any> = mutableMapOf(),
) {
    this.info("$message${getVariablesAsString(variables)}")
}

/**
 * Logs a DEBUG-level message indicating successful completion of a BPMN delegate execution.
 *
 * @param message custom message to log; defaults to `"Delegate executed successfully"`
 * @param variables optional map of process variables to include in the log output
 */
fun Logger.logDelegateExecutionComplete(
    message: String = "Delegate executed successfully",
    variables: Map<Any, Any> = mutableMapOf(),
) {
    this.debug("$message${getVariablesAsString(variables)}")
}
