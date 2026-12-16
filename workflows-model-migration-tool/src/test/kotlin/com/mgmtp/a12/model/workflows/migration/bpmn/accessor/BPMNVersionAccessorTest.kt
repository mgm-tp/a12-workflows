/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.model.workflows.migration.bpmn.accessor

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

private class BPMNVersionAccessorTest {

    companion object {
        var bpmnVersionAccessor: BPMNVersionAccessor = BPMNVersionAccessor("", "")
    }

    @Test
    fun `should set and get version successfully`() {
        // given
        bpmnVersionAccessor.sourceModelVersion = "1.0.0"
        bpmnVersionAccessor.targetModelVersion = "2.0.0"

        // when, then
        bpmnVersionAccessor.sourceModelVersion shouldBe "1.0.0"
        bpmnVersionAccessor.targetModelVersion shouldBe "2.0.0"
    }
}
