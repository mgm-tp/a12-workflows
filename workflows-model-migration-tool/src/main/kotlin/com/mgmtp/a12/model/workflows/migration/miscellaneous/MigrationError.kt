/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.miscellaneous

/**
 * Describes a single error that occurred during a migration run.
 *
 * @property errorType category of the error as defined by [MigrationErrorType]
 * @property elementId optional ID of the BPMN/model element that caused the error; empty if not
 *   applicable
 * @property message human-readable description of the error; empty if not provided
 */
data class MigrationError(val errorType: MigrationErrorType, var elementId: String = "", var message: String = "")
