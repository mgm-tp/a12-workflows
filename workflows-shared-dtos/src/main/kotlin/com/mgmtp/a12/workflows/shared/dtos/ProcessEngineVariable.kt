/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.shared.dtos

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.io.Serializable

/**
 * Wraps a single typed process variable value for transfer between the Workflows engine and clients.
 *
 * Unknown JSON properties are silently ignored during deserialization to maintain forward
 * compatibility with future process engine variable envelopes.
 *
 * @param T the type of the variable value
 * @property value the actual variable value
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class ProcessEngineVariable<T>(val value: T) : Serializable
