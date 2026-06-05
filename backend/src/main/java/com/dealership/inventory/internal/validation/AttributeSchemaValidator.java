package com.dealership.inventory.internal.validation;

import com.dealership.inventory.AttributeDef;
import com.dealership.shared.ValidationException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Validates the shape of a vehicle type's attribute schema. The schema itself
 * is data (it changes at runtime when types are added), so this guards what a
 * compile-time model would otherwise guarantee.
 */
@Component
public class AttributeSchemaValidator {

    private static final Pattern KEY_PATTERN = Pattern.compile("^[a-z][a-z0-9_]{0,49}$");
    private static final Set<String> TYPES = Set.of("number", "string", "boolean", "enum");
    private static final Map<String, Set<String>> FILTER_TYPES_BY_TYPE = Map.of(
            "number", Set.of("range", "select"),
            "string", Set.of("text", "select"),
            "boolean", Set.of("boolean"),
            "enum", Set.of("select"));
    private static final Set<String> REQUIRED_LABEL_LANGUAGES = Set.of("en", "de");

    public void validate(List<AttributeDef> schema) {
        if (schema == null) {
            throw new ValidationException("attributeSchema must not be null");
        }
        List<String> errors = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();
        for (int i = 0; i < schema.size(); i++) {
            AttributeDef def = schema.get(i);
            String at = "attribute[" + i + "]";
            if (def == null) {
                errors.add(at + ": must not be null");
                continue;
            }
            validateKey(def, at, seenKeys, errors);
            validateType(def, at, errors);
            validateLabels(def.labels(), at, errors);
            validateFilter(def, at, errors);
            validateEnumValues(def, at, errors);
        }
        if (!errors.isEmpty()) {
            throw new ValidationException("Invalid attribute schema: " + String.join("; ", errors));
        }
    }

    public void validateTypeLabels(Map<String, String> labels) {
        List<String> errors = new ArrayList<>();
        validateLabels(labels, "type", errors);
        if (!errors.isEmpty()) {
            throw new ValidationException("Invalid labels: " + String.join("; ", errors));
        }
    }

    private void validateKey(AttributeDef def, String at, Set<String> seenKeys, List<String> errors) {
        if (def.key() == null || !KEY_PATTERN.matcher(def.key()).matches()) {
            errors.add(at + ": key must match " + KEY_PATTERN.pattern());
            return;
        }
        if (!seenKeys.add(def.key())) {
            errors.add(at + ": duplicate key '" + def.key() + "'");
        }
    }

    private void validateType(AttributeDef def, String at, List<String> errors) {
        if (def.type() == null || !TYPES.contains(def.type())) {
            errors.add(at + ": type must be one of " + TYPES);
        }
    }

    private void validateLabels(Map<String, String> labels, String at, List<String> errors) {
        if (labels == null) {
            errors.add(at + ": labels must not be null");
            return;
        }
        for (String language : REQUIRED_LABEL_LANGUAGES) {
            String label = labels.get(language);
            if (label == null || label.isBlank()) {
                errors.add(at + ": labels must contain a non-blank '" + language + "' entry");
            }
        }
    }

    private void validateFilter(AttributeDef def, String at, List<String> errors) {
        if (!def.filterable()) {
            return;
        }
        Set<String> allowed = def.type() == null ? null : FILTER_TYPES_BY_TYPE.get(def.type());
        if (allowed == null) {
            return; // type error already reported
        }
        if (def.filterType() == null || !allowed.contains(def.filterType())) {
            errors.add(at + ": filterType must be one of " + allowed + " for type '" + def.type() + "'");
        }
    }

    private void validateEnumValues(AttributeDef def, String at, List<String> errors) {
        if (!"enum".equals(def.type())) {
            if (def.enumValues() != null && !def.enumValues().isEmpty()) {
                errors.add(at + ": enumValues are only allowed for type 'enum'");
            }
            return;
        }
        if (def.enumValues() == null || def.enumValues().isEmpty()) {
            errors.add(at + ": enumValues must not be empty for type 'enum'");
            return;
        }
        if (def.enumValues().stream().anyMatch(value -> value == null || value.isBlank())) {
            errors.add(at + ": enumValues must not contain blank entries");
        }
        if (def.enumValues().stream().distinct().count() != def.enumValues().size()) {
            errors.add(at + ": enumValues must be distinct");
        }
    }
}
