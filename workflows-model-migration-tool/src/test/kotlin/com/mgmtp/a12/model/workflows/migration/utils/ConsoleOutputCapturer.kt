/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.utils

import java.io.*
import java.util.*

/**
 * Captures the output written to System.out
 */
class ConsoleOutputCapturer {
    private var baos: ByteArrayOutputStream? = null
    private var previous: PrintStream? = null
    private var capturing = false
    fun start() {
        if (capturing) {
            return
        }
        capturing = true
        previous = System.out
        baos = ByteArrayOutputStream()
        val outputStreamCombiner = OutputStreamCombiner(arrayListOf(previous, baos))
        val custom = runCatching {
            PrintStream(outputStreamCombiner, false, "UTF-8")
        }.getOrElse { exception -> throw RuntimeException(exception) }
        System.setOut(custom)
    }

    fun stop(): String {
        if (!capturing) {
            return ""
        }
        System.setOut(previous)
        val capturedValue = baos?.toString("utf-8")
        baos?.close()
        baos = null
        previous = null
        capturing = false
        return capturedValue.toString()
    }

    private class OutputStreamCombiner(private val outputStreams: List<OutputStream?>) : OutputStream() {
        @Throws(IOException::class)
        override fun write(b: Int) = outputStreams.forEach { it?.write(b) }

        @Throws(IOException::class)
        override fun flush() = outputStreams.forEach { it?.flush() }

        @Throws(IOException::class)
        override fun close() = outputStreams.forEach { it?.close() }
    }
}
