/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration

import com.mgmtp.a12.model.workflows.migration.accessor.VersionAccessor
import com.mgmtp.a12.model.workflows.migration.config.MigratorConfigLoader
import com.mgmtp.a12.model.workflows.migration.config.MigratorConfigLocator
import com.mgmtp.a12.model.workflows.migration.config.types.MigrationConfig
import com.mgmtp.a12.model.workflows.migration.exception.MigrationException
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationError
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationErrorType
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationResult
import com.mgmtp.a12.model.workflows.migration.miscellaneous.MigrationResultType
import com.mgmtp.a12.model.workflows.migration.step.MigrationStepExecutor
import com.mgmtp.a12.model.workflows.migration.utils.XmlUtil
import com.mgmtp.a12.model.workflows.migration.utils.stream.StreamSource
import com.mgmtp.a12.model.workflows.migration.validation.ModelValidator
import com.mgmtp.a12.model.workflows.migration.validation.SchemaValidator
import org.jdom2.Document
import org.jdom2.JDOMException
import java.io.IOException
import java.util.*

/**
 * Instantiates a new Migrator.
 *
 * @param versionAccessor       the accessor for source and target model versions
 * @param migratorConfigLocator the migrator config locator
 * @param schemaValidator       the schema validator
 * @param modelValidator        the model validator
 */
class WorkflowsMigrator(
    private val versionAccessor: VersionAccessor,
    private val migratorConfigLocator: MigratorConfigLocator,
    private val schemaValidator: SchemaValidator,
    private val modelValidator: ModelValidator,
    private val optionalSteps: List<String>,
    private var skipModelValidation: Boolean = false,
) {

    /**
     * Conduct the actual migration and write the migrated model to modelSource
     *
     * @param modelSource Content of model as writable stream source
     * @return Result of migration
     */
    fun migrate(modelSource: StreamSource): MigrationResult = migrate(modelSource, buildMigrationStepExecutor())

    /**
     * Conduct the actual migration. Migrates the model document in-place.
     *
     * @param document           the model as a jdom2 Document
     * @return Result of migration
     */
    fun migrate(document: Document): MigrationResult = migrate(document, buildMigrationStepExecutor())

    /**
     * Batch execution of migration. Writes each migrated model to modelSource
     *
     * @param modelSources List of models to migrate
     * @return List of migration results, that is in the same order as modelsSources.
     */
    fun migrate(modelSources: List<StreamSource>): List<MigrationResult> {
        val stepExecutor = buildMigrationStepExecutor()
        val results: MutableList<MigrationResult> = mutableListOf()
        modelSources.forEach { results.add(migrate(it, stepExecutor)) }
        return results
    }

    /**
     * Controls whether post-migration schema validation is skipped.
     *
     * When `true` the migrator does not call [SchemaValidator.validate] after migration. Useful
     * for tests or documents known to deviate from the schema.
     */
    fun skipModelValidation(skipModelValidation: Boolean) {
        this.skipModelValidation = skipModelValidation
    }

    // Privates
    private fun migrate(streamSource: StreamSource, stepExecutor: MigrationStepExecutor): MigrationResult {
        try {
            val document = parseSource(streamSource)

            val migrationResult = migrate(document, stepExecutor)

            if (migrationResult.type == MigrationResultType.SUCCESSFUL) {
                writeMigratedDocumentContent(streamSource, document)
            }
            return migrationResult
        } catch (migExcp: MigrationException) {
            return MigrationResult.createWithError(migExcp.error)
        } catch (e: Exception) {
            return MigrationResult.createWithError(
                MigrationError(MigrationErrorType.UNKNOWN_ERROR, message = e.message!!),
            )
        }
    }

    private fun migrate(doc: Document, stepExecutor: MigrationStepExecutor): MigrationResult {
        try {
            modelValidator.validate(doc, versionAccessor.sourceModelVersion)
            val migrationResult = MigrationResult(MigrationResultType.SUCCESSFUL)

            stepExecutor.execute(doc, migrationResult)

            if (!skipModelValidation) {
                schemaValidator.validate(doc, migrationResult)
            }
            return migrationResult
        } catch (migExcp: MigrationException) {
            return MigrationResult.createWithError(migExcp.error)
        } catch (e: Exception) {
            e.printStackTrace()
            return MigrationResult.createWithError(
                MigrationError(MigrationErrorType.UNKNOWN_ERROR, message = e.message!!),
            )
        }
    }

    @Throws(MigrationException::class)
    private fun writeMigratedDocumentContent(streamSource: StreamSource, document: Document) {
        try {
            streamSource.getOutput().use { outputStream ->
                XmlUtil.serializeModel(
                    outputStream,
                    document,
                )
            }
        } catch (e: IOException) {
            throw MigrationException(
                MigrationError(
                    MigrationErrorType.MODEL_CONTENT_RESULT_NOT_WRITABLE,
                    message = "Writing migrated model failed: ${e.message}",
                ),
            )
        }
    }

    @Throws(MigrationException::class)
    private fun parseSource(streamSource: StreamSource): Document {
        var document: Document
        try {
            streamSource.getInput().use {
                document = XmlUtil.parseModel(it)
                val path = streamSource.getModelFilePath()
                document.setProperty(
                    WorkflowsMigratorCLI.FILE_PATH_KEY,
                    path?.toAbsolutePath().toString(),
                )
            }
            return document
        } catch (exception: JDOMException) {
            throw MigrationException(
                MigrationError(
                    MigrationErrorType.MODEL_CONTENT_INVALID_XML,
                    message = "parsing source failed: ${exception.message}",
                ),
            )
        }
    }

    private fun buildMigrationStepExecutor(): MigrationStepExecutor = MigrationStepExecutor(versionAccessor, loadConfiguration(), Optional.empty(), Optional.of(optionalSteps))

    private fun loadConfiguration(): MigrationConfig {
        val config = migratorConfigLocator.locate()
            ?: throw MigrationException(
                MigrationError(
                    MigrationErrorType.CONFIG_FILE_NOT_FOUND,
                    message = "Input stream of configuration file must not be NULL!",
                ),
            )
        return MigratorConfigLoader().load(config)
    }

    /**
     * Fluent builder for [WorkflowsMigrator].
     *
     * All required components ([VersionAccessor], [MigratorConfigLocator], [SchemaValidator],
     * [ModelValidator]) must be set before calling [build].
     * Prefer using [BPMNMigratorBuilder] for BPMN migrations, which pre-configures these
     * components automatically.
     */
    open class Builder {
        private lateinit var versionAccessor: VersionAccessor
        private lateinit var configLocator: MigratorConfigLocator
        private lateinit var schemaValidator: SchemaValidator
        private lateinit var modelValidator: ModelValidator
        private var optionalSteps: List<String> = emptyList()

        /** Sets the [VersionAccessor] that supplies source and target model versions. */
        fun withVersionAccessor(versionAccessor: VersionAccessor) {
            this.versionAccessor = versionAccessor
        }

        /** Sets the [MigratorConfigLocator] that provides the migration step configuration. */
        fun withConfigLocator(configLocator: MigratorConfigLocator): Builder = apply {
            this.configLocator = configLocator
        }

        /** Sets the [SchemaValidator] that validates the migrated document against the target schema. */
        fun withSchemaValidator(schemaValidator: SchemaValidator): Builder = apply {
            this.schemaValidator = schemaValidator
        }

        /** IDs of optional migration steps to activate; optional steps run only when listed here. */
        fun withOptionalSteps(optionalSteps: List<String>): Builder = apply {
            this.optionalSteps = optionalSteps
        }

        /** Sets the [ModelValidator] that checks the input document is a valid A12 model. */
        fun withModelValidator(modelValidator: ModelValidator): Builder = apply {
            this.modelValidator = modelValidator
        }

        /**
         * Builds the configured [WorkflowsMigrator].
         *
         * @throws UninitializedPropertyAccessException if a required component has not been set
         */
        fun build(): WorkflowsMigrator = WorkflowsMigrator(
            versionAccessor,
            configLocator,
            schemaValidator,
            modelValidator,
            optionalSteps,
        )
    }
}
