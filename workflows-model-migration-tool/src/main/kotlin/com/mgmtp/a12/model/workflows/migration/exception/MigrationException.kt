/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.exception

import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationError

/**
 * Exception that results in abort of migration.
 */
class MigrationException(val error: MigrationError) : RuntimeException(error.message)
