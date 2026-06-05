package com.dealership.catalog.internal.service;

import com.dealership.catalog.internal.dto.AttrCondition;
import com.dealership.catalog.internal.dto.CatalogVehicle;
import com.dealership.catalog.internal.dto.SearchCriteria;
import com.dealership.catalog.internal.dto.SearchResult;
import com.dealership.catalog.internal.repository.CatalogSearchRepository;
import com.dealership.inventory.AttributeDef;
import com.dealership.inventory.InventoryApi;
import com.dealership.inventory.VehicleTypeInfo;
import com.dealership.shared.NotFoundException;
import com.dealership.shared.ValidationException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Public read side. Attribute filters are validated against the type's
 * attribute schema (via the inventory module's published API) before any SQL
 * is generated; listing pages are cached for 60 seconds.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CatalogServiceImpl implements CatalogService {

    private static final Set<String> STATUSES = Set.of("AVAILABLE", "RESERVED", "SOLD");

    private final CatalogSearchRepository repository;
    private final InventoryApi inventory;

    @Override
    @Cacheable(CACHE_NAME)
    public SearchResult search(SearchCriteria criteria) {
        validateStatus(criteria.status());
        List<AttrCondition> conditions = resolveAttrConditions(criteria);
        return repository.search(criteria, conditions);
    }

    @Override
    public CatalogVehicle getVehicle(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Vehicle " + id + " does not exist"));
    }

    @Override
    public List<CatalogVehicle> compare(List<Long> ids) {
        if (ids.size() < 2 || ids.size() > 4) {
            throw new ValidationException("Comparison requires between 2 and 4 vehicle ids");
        }
        List<CatalogVehicle> vehicles = repository.findByIds(ids);
        if (vehicles.size() != ids.stream().distinct().count()) {
            throw new NotFoundException("One or more vehicles do not exist");
        }
        return vehicles;
    }

    private void validateStatus(String status) {
        if (status != null && !STATUSES.contains(status)) {
            throw new ValidationException("Unknown status '" + status + "'",
                    Map.of("status", "must be one of " + STATUSES));
        }
    }

    private List<AttrCondition> resolveAttrConditions(SearchCriteria criteria) {
        if (criteria.attrFilters().isEmpty()) {
            return List.of();
        }
        if (criteria.type() == null) {
            throw new ValidationException("Attribute filters require a 'type' parameter",
                    Map.of("type", "required when attr.* filters are used"));
        }
        VehicleTypeInfo type = inventory.findVehicleType(criteria.type())
                .orElseThrow(() -> new ValidationException("Unknown vehicle type '" + criteria.type() + "'",
                        Map.of("type", "unknown vehicle type")));
        Map<String, AttributeDef> defsByKey = type.attributeSchema().stream()
                .collect(Collectors.toMap(AttributeDef::key, Function.identity()));

        List<AttrCondition> conditions = new ArrayList<>();
        Map<String, String> errors = new LinkedHashMap<>();

        for (Map.Entry<String, String> filter : criteria.attrFilters().entrySet()) {
            String rawKey = filter.getKey();
            String bound = null;
            String key = rawKey;
            if (rawKey.endsWith(".min")) {
                bound = "min";
                key = rawKey.substring(0, rawKey.length() - 4);
            } else if (rawKey.endsWith(".max")) {
                bound = "max";
                key = rawKey.substring(0, rawKey.length() - 4);
            }

            AttributeDef def = defsByKey.get(key);
            String field = "attr." + rawKey;
            if (def == null || !def.filterable()) {
                errors.put(field, "not a filterable attribute of type '" + criteria.type() + "'");
                continue;
            }
            resolveCondition(def, bound, filter.getValue(), field, conditions, errors);
        }

        if (!errors.isEmpty()) {
            log.warn("Rejected search with invalid attribute filters: {}", errors.keySet());
            throw new ValidationException("Invalid attribute filters", errors);
        }
        return conditions;
    }

    private void resolveCondition(AttributeDef def, String bound, String value, String field,
            List<AttrCondition> conditions, Map<String, String> errors) {
        if (bound != null) {
            if (!"number".equals(def.type())) {
                errors.put(field, "range bounds are only valid for number attributes");
                return;
            }
            BigDecimal number = parseNumber(value, field, errors);
            if (number != null) {
                conditions.add(new AttrCondition(def.key(),
                        "min".equals(bound) ? AttrCondition.Op.GTE : AttrCondition.Op.LTE, number));
            }
            return;
        }
        switch (def.type()) {
            case "number" -> {
                BigDecimal number = parseNumber(value, field, errors);
                if (number != null) {
                    conditions.add(new AttrCondition(def.key(), AttrCondition.Op.EQ_NUMBER, number));
                }
            }
            case "boolean" -> {
                if (!"true".equals(value) && !"false".equals(value)) {
                    errors.put(field, "must be 'true' or 'false'");
                } else {
                    conditions.add(new AttrCondition(def.key(), AttrCondition.Op.EQ_BOOLEAN,
                            Boolean.valueOf(value)));
                }
            }
            case "enum" -> {
                if (!def.enumValues().contains(value)) {
                    errors.put(field, "must be one of " + def.enumValues());
                } else {
                    conditions.add(new AttrCondition(def.key(), AttrCondition.Op.EQ_TEXT, value));
                }
            }
            default -> conditions.add(new AttrCondition(def.key(), AttrCondition.Op.EQ_TEXT, value));
        }
    }

    private BigDecimal parseNumber(String value, String field, Map<String, String> errors) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            errors.put(field, "must be a number");
            return null;
        }
    }
}
