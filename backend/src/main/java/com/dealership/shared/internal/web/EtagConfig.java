package com.dealership.shared.internal.web;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

/**
 * ETags for the public read endpoints: clients (and the Next.js server) get
 * 304 Not Modified for unchanged listing/type payloads — HTTP-level caching
 * on top of the in-process cache.
 */
@Configuration
class EtagConfig {

    @Bean
    FilterRegistrationBean<ShallowEtagHeaderFilter> etagFilter() {
        FilterRegistrationBean<ShallowEtagHeaderFilter> registration =
                new FilterRegistrationBean<>(new ShallowEtagHeaderFilter());
        registration.addUrlPatterns("/api/v1/vehicles", "/api/v1/vehicles/*",
                "/api/v1/vehicle-types", "/api/v1/vehicle-types/*");
        return registration;
    }
}
