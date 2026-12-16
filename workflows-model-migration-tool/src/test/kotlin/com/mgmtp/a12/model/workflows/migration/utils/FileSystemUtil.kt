/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.utils

import com.mgmtp.a12.model.workflows.migration.utils.XmlUtil.parseModel
import org.jdom2.Document
import org.jdom2.JDOMException
import java.io.FileInputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

object FileSystemUtil {
    fun removeDirectoryWithContents(directory: Path?) {
        try {
            Files.walk(directory)
                .sorted(Comparator.reverseOrder())
                .map { it.toFile() }
                .forEach { it.delete() }
        } catch (e: IOException) {
            e.printStackTrace(System.err)
        }
    }

    @Throws(IOException::class, JDOMException::class)
    fun getDocument(path: Path): Document = parseModel(FileInputStream(path.toFile()))
}
