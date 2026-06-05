package com.dealership.catalog.internal.dto;

import com.fasterxml.jackson.annotation.JsonRawValue;

/**
 * A vehicle as the public catalog exposes it. Attributes are passed through
 * as raw JSON — the catalog never interprets them; the frontend renders them
 * against the type's attribute schema.
 */
public record CatalogVehicle(
        Long id,
        String typeKey,
        String brand,
        String model,
        int year,
        long priceCents,
        String status,
        @JsonRawValue String attributes,
        String imageUrl,
        long version) {
}
