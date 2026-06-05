package com.dealership.shared.internal.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Enables Spring's cache abstraction. The provider is Caffeine (in-process);
 * cache names and sizing live in application.yml so a distributed provider
 * is a configuration swap, not a code change.
 */
@Configuration
@EnableCaching
class CacheConfig {
}
