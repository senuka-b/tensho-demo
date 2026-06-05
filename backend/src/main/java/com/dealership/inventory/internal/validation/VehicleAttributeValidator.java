package com.dealership.inventory.internal.validation;

import com.dealership.inventory.AttributeDef;
import com.dealership.shared.ValidationException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Validates a vehicle's JSONB attributes against its type's attribute schema:
 * no unknown keys, all required attributes present, values match the declared
 * type, enum values within the allowed set. Errors are reported per field so
 * the admin form can mark the exact inputs.
 */
@Component
public class VehicleAttributeValidator {

    public void validate(List<AttributeDef> schema, Map<String, Object> attributes) {
        Map<String, AttributeDef> defsByKey = schema.stream()
                .collect(Collectors.toMap(AttributeDef::key, Function.identity()));
        Map<String, String> errors = new LinkedHashMap<>();

        for (Map.Entry<String, Object> entry : attributes.entrySet()) {
            AttributeDef def = defsByKey.get(entry.getKey());
            if (def == null) {
                errors.put("attributes." + entry.getKey(), "unknown attribute for this vehicle type");
                continue;
            }
            checkValue(def, entry.getValue(), errors);
        }

        for (AttributeDef def : schema) {
            if (def.required() && attributes.get(def.key()) == null) {
                errors.put("attributes." + def.key(), "required attribute is missing");
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Vehicle attributes do not match the type's schema", errors);
        }
    }

    private void checkValue(AttributeDef def, Object value, Map<String, String> errors) {
        if (value == null) {
            return; // absence of an optional attribute; required-ness is checked separately
        }
        String field = "attributes." + def.key();
        switch (def.type()) {
            case "number" -> {
                if (!(value instanceof Number)) {
                    errors.put(field, "must be a number");
                }
            }
            case "string" -> {
                if (!(value instanceof String)) {
                    errors.put(field, "must be a string");
                }
            }
            case "boolean" -> {
                if (!(value instanceof Boolean)) {
                    errors.put(field, "must be a boolean");
                }
            }
            case "enum" -> {
                if (!(value instanceof String string) || !def.enumValues().contains(string)) {
                    errors.put(field, "must be one of " + def.enumValues());
                }
            }
            default -> errors.put(field, "unsupported attribute type '" + def.type() + "'");
        }
    }
}
