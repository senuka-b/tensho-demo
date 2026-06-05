package com.dealership.catalog.internal.dto;

import java.util.SortedMap;

/**
 * Normalized search input. Also serves as the cache key for listing pages —
 * attribute filters are kept sorted so equal queries hash identically.
 */
public record SearchCriteria(
        String type,
        String q,
        String status,
        Long priceMin,
        Long priceMax,
        SortedMap<String, String> attrFilters,
        String sort,
        int page,
        int size) {
}
