/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.extension.internal.utils

import java.time.Instant
import java.util.concurrent.TimeUnit

/**
 * For better precision get timestamp from epoch in nanos. Also consistent with DS timestamp.
 *
 * @return current count of nanos since epoch.
 */
fun getNanosSinceEpoch(): Long {
    val now = Instant.now()
    return TimeUnit.SECONDS.toNanos(now.epochSecond) + now.nano
}
