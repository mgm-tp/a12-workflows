/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.util

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.kotlinModule
import com.mgmtp.a12.workflows.engine.internal.defaultDateFormat
import org.springframework.beans.factory.config.BeanPostProcessor
import org.springframework.stereotype.Component

// Necessary because SevenWebclientContext defines their own object mapper
@Component
class ObjectMapperPostProcessor : BeanPostProcessor {
    override fun postProcessAfterInitialization(bean: Any, beanName: String): Any {
        if (bean is ObjectMapper) {
            bean.dateFormat = defaultDateFormat
            bean.registerModules(kotlinModule())
        }
        return bean
    }
}
