package com.dealership.inventory;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * A vehicle type as exposed to other modules and the API: its key, localized
 * labels and the attribute schema that vehicles of this type conform to.
 */
public record VehicleTypeInfo(
        Long id,
        String typeKey,
        Map<String, String> labels,
        List<AttributeDef> attributeSchema,
        OffsetDateTime createdAt) {
}
