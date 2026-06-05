package com.dealership.shared;

public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(409, "Conflict", message);
    }
}
