/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.utils

import com.mgmtp.a12.model.workflows.migration.utils.stream.StreamSource
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.util.*

class TestStreamSource(
    private val inputPath: Path,
    private val outputPath: Path,
    private val outputStream: ByteArrayOutputStream = ByteArrayOutputStream(),
) : StreamSource {
    override fun getOutput(): OutputStream = outputStream
    override fun getModelFilePath(): Path = outputPath

    @Throws(IOException::class)
    override fun getInput(): InputStream = Files.newInputStream(inputPath)

    fun getOutputStream(): ByteArray = outputStream.toByteArray()
}
