package com.dealership.shared;

import java.util.Map;

public class ValidationException extends ApiException {

    private final Map<String, String> errors;

    public ValidationException(String message) {
        this(message, Map.of());
    }

    public ValidationException(String message, Map<String, String> errors) {
        super(400, "Invalid request", message);
        this.errors = Map.copyOf(errors);
    }

    /** Field-level errors keyed by field name; empty when not applicable. */
    public Map<String, String> errors() {
        return errors;
    }
}
