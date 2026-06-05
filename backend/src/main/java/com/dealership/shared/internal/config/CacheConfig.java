package com.dealership.shared.internal.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Caffeine-backed cache abstraction. Two strategies:
 * - vehicle-types: small, no TTL — evicted directly on registry writes so a
 *   newly added type is visible immediately;
 * - vehicle-listings: keyed by search criteria, 60s TTL — listing staleness
 *   is bounded instead of plumbing eviction through every vehicle write.
 * Swapping to a distributed provider (Redis) is a config change, not a code change.
 */
@Configuration
@EnableCaching
class CacheConfig {

    @Bean
    CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();
        manager.registerCustomCache("vehicle-types",
                Caffeine.newBuilder().maximumSize(100).build());
        manager.registerCustomCache("vehicle-listings",
                Caffeine.newBuilder().maximumSize(500).expireAfterWrite(Duration.ofSeconds(60)).build());
        return manager;
    }
}
