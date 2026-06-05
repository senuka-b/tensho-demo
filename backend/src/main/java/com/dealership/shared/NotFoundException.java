package com.dealership.shared;

public class NotFoundException extends ApiException {

    public NotFoundException(String message) {
        super(404, "Not found", message);
    }
}
