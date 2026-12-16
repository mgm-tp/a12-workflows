/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.exception

/**
 * Identifies that the element was search could not be found in dom document.
 */
class JaxbAccessException : RuntimeException {

    constructor(message: String, cause: Throwable) : super(message, cause)
    constructor(message: String) : super(message)
}
