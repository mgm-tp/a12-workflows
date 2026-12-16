/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.utils.stream

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Path
import java.util.*

/**
 * Simple interface for objects that are sources for an [InputStream].
 *
 *
 *
 * Allow one to read the underlying content stream multiple times.
 *
 */
interface StreamSource {

    /**
     * Return an [InputStream].
     *
     * It is expected that each call creates a *fresh* stream.
     *
     * This requirement is particularly important when you consider an API such
     * as JavaMail, which needs to be able to read the stream multiple times when
     * creating mail attachments. For such a use case, it is *required*
     * that each `getInputStream()` call returns a fresh stream.
     * @return the input stream for the underlying resource (must not be `null`)
     * @throws IOException if the stream could not be opened
     */
    @Throws(IOException::class)
    fun getInput(): InputStream

    /**
     * Return an [OutputStream] for the underlying resource, allowing to (over-)write its content.
     *
     * @throws IOException if the stream could not be opened
     * @see .getInput
     */
    @Throws(IOException::class)
    fun getOutput(): OutputStream

    /**
     * Returns the file-system path of the underlying model file, or `null` if not applicable
     * (e.g. for in-memory sources).
     */
    fun getModelFilePath(): Path?
}
