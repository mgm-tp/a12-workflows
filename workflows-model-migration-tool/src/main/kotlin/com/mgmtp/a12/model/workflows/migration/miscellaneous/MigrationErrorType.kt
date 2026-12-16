/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.miscellaneous

/**
 * Categories of errors that can occur during a model migration run.
 *
 * These values are set on [MigrationError.errorType] and allow callers to programmatically
 * distinguish between different failure causes.
 */
enum class MigrationErrorType {
    /** An unexpected error with no more specific category. */
    UNKNOWN_ERROR,

    /** The migration configuration file could not be located. */
    CONFIG_FILE_NOT_FOUND,

    /** The migration configuration file was found but could not be read. */
    CONFIG_FILE_NOT_READABLE,

    /** The migration configuration file contains invalid XML. */
    CONFIG_FILE_INVALID_XML,

    /** The source model version is not supported by any available migration step. */
    UNSUPPORTED_SOURCE_MODEL_VERSION,

    /** The model file does not contain valid XML. */
    MODEL_CONTENT_INVALID_XML,

    /** The model file's embedded version does not match the expected source version. */
    MODEL_CONTENT_UNEXPECTED_SOURCE_VERSION,

    /** The model content is structurally unsupported by the migrator. */
    MODEL_CONTENT_NOT_SUPPORTED,

    /** The migrated model is not valid against the target XML schema. */
    MODEL_CONTENT_RESULT_INVALID_XML,

    /** The migrated model could not be written to the output stream. */
    MODEL_CONTENT_RESULT_NOT_WRITABLE,

    /** A migration step has an unsupported configuration type. */
    STEP_UNSUPPORTED_TYPE,

    /** A migration step failed while transforming the document. */
    STEP_MIGRATION_ERROR,

    /** An error occurred while serializing or deserializing model data. */
    SERIALIZATION_ERROR,
}
