package com.dealership.inventory;

import java.util.List;
import java.util.Map;

/**
 * One attribute definition inside a vehicle type's schema. The schema drives
 * validation of vehicle attributes on write and dynamic filter/form rendering
 * in the frontend.
 *
 * @param key        snake_case identifier, e.g. {@code range_km}
 * @param type       one of {@code number}, {@code string}, {@code boolean}, {@code enum}
 * @param unit       optional display unit, e.g. {@code km}
 * @param labels     localized display names keyed by language ({@code en}, {@code de})
 * @param required   whether vehicles of this type must provide the attribute
 * @param filterable whether the catalog exposes a filter for the attribute
 * @param filterType one of {@code range}, {@code select}, {@code boolean}, {@code text};
 *                   required when {@code filterable} is true
 * @param enumValues allowed values; required when {@code type} is {@code enum}
 */
public record AttributeDef(
        String key,
        String type,
        String unit,
        Map<String, String> labels,
        Boolean required,
        Boolean filterable,
        String filterType,
        List<String> enumValues) {

    public AttributeDef {
        // absent flags mean false — keeps hand-written schema JSON terse
        required = required != null && required;
        filterable = filterable != null && filterable;
    }
}
