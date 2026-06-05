package com.dealership.catalog.internal.controller;

import com.dealership.catalog.internal.dto.CatalogVehicle;
import com.dealership.catalog.internal.dto.SearchCriteria;
import com.dealership.catalog.internal.dto.SearchResult;
import com.dealership.catalog.internal.service.CatalogService;
import com.dealership.shared.ValidationException;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public catalog endpoints: search/filter/paginate, detail and comparison.
 * Attribute filters arrive as {@code attr.<key>=v} / {@code attr.<key>.min=v}
 * query parameters, driven by the type's attribute schema.
 */
@RestController
@RequestMapping("/api/v1/vehicles")
class CatalogController {

    private static final String ATTR_PREFIX = "attr.";

    private final CatalogService service;

    CatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping
    SearchResult search(@RequestParam Map<String, String> params) {
        SortedMap<String, String> attrFilters = new TreeMap<>();
        params.forEach((key, value) -> {
            if (key.startsWith(ATTR_PREFIX)) {
                attrFilters.put(key.substring(ATTR_PREFIX.length()), value);
            }
        });

        int page = Math.max(0, parseInt(params.get("page"), 0, "page"));
        int size = Math.clamp(parseInt(params.get("size"), 12, "size"), 1, 50);

        SearchCriteria criteria = new SearchCriteria(
                blankToNull(params.get("type")),
                blankToNull(params.get("q")),
                blankToNull(params.get("status")),
                parseLong(params.get("priceMin"), "priceMin"),
                parseLong(params.get("priceMax"), "priceMax"),
                attrFilters,
                blankToNull(params.get("sort")),
                page,
                size);
        return service.search(criteria);
    }

    @GetMapping("/compare")
    List<CatalogVehicle> compare(@RequestParam List<Long> ids) {
        return service.compare(ids);
    }

    @GetMapping("/{id}")
    CatalogVehicle detail(@PathVariable long id) {
        return service.getVehicle(id);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static int parseInt(String value, int defaultValue, String field) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid query parameters", Map.of(field, "must be an integer"));
        }
    }

    private static Long parseLong(String value, String field) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid query parameters", Map.of(field, "must be an integer"));
        }
    }
}
