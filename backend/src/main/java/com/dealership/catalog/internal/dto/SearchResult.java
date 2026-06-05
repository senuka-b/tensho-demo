package com.dealership.catalog.internal.dto;

import java.util.List;

public record SearchResult(
        List<CatalogVehicle> items,
        int page,
        int size,
        long totalItems,
        int totalPages) {
}
