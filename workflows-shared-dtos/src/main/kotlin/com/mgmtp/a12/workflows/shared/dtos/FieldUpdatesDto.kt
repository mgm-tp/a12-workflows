/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.shared.dtos

/**
 * Process variable updates collected from the sync-annotated fields of one or more documents,
 * to be applied to the process instance.
 *
 * @property modificationMap process variable name to new value; `null` sets the variable to null
 */
data class FieldUpdatesDto(
    val modificationMap: Map<String, Any?>,
)
