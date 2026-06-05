package com.dealership.shared;

public class ValidationException extends ApiException {

    public ValidationException(String message) {
        super(400, "Invalid request", message);
    }
}
