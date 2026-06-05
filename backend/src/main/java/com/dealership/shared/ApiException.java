package com.dealership.shared;

/**
 * Base class for exceptions that map directly to an RFC 7807 problem-details
 * response. Modules throw subclasses; the shared exception handler renders them.
 */
public abstract class ApiException extends RuntimeException {

    private final int status;
    private final String title;

    protected ApiException(int status, String title, String message) {
        super(message);
        this.status = status;
        this.title = title;
    }

    public int status() {
        return status;
    }

    public String title() {
        return title;
    }
}
