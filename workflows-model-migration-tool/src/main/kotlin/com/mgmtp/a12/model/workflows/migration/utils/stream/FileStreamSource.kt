/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.utils.stream

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.util.*

/**
 * File based implementation of [StreamSource]
 *
 */
class FileStreamSource : StreamSource {
    private val inputPath: Path
    private val outputPath: Path

    /**
     * Creates a [StreamSource] based on content of the given file.
     *
     * @param pathname A pathname string. Must not be null.
     * @see
     */
    constructor(pathname: Path) {
        inputPath = pathname
        outputPath = inputPath
    }

    /**
     * Instantiates a new File stream source.
     *
     * @param inputPathname the input pathname
     * @param outputPathname the output pathname
     */
    constructor(inputPathname: Path, outputPathname: Path) {
        inputPath = inputPathname
        outputPath = outputPathname
    }

    @Throws(IOException::class)
    override fun getOutput(): OutputStream = Files.newOutputStream(outputPath)

    override fun getModelFilePath(): Path = inputPath

    @Throws(IOException::class)
    override fun getInput(): InputStream = Files.newInputStream(inputPath)
}
