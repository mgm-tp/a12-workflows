/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.autoconfigure

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.cache.CacheManager
import org.springframework.cache.support.NoOpCacheManager
import org.springframework.context.annotation.Bean

/**
 * Supplies a fallback [CacheManager] so the application context can start when Spring caching is
 * enabled but no cache provider is configured.
 *
 * uaa-authentication's `JwtTokenConfig` is annotated with `@EnableCaching`, which activates the
 * caching infrastructure and therefore requires a [CacheManager] bean. Spring Boot 4 moved its
 * cache auto-configuration into the optional `spring-boot-cache` module, which is not on the
 * engine's classpath, so no [CacheManager] would otherwise be provided.
 *
 * The bean is guarded by [ConditionalOnMissingBean]: downstream projects that build on
 * workflows-engine can declare their own [CacheManager] (e.g. a clustered one for replicated token
 * storage) and it will take precedence over this no-op default.
 */
@AutoConfiguration
class WorkflowsCacheAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(CacheManager::class)
    fun cacheManager(): CacheManager = NoOpCacheManager()
}
