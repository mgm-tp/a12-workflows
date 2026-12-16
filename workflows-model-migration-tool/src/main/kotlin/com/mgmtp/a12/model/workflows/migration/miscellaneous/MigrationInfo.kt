/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.miscellaneous

/**
 * An informational message produced by a migration step.
 *
 * @property elementId optional ID of the BPMN/model element the message relates to; empty if
 *   not applicable
 * @property message human-readable description of the action taken or observation made
 */
data class MigrationInfo(var elementId: String = "", var message: String = "")
