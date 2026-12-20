package com.pragma.traceability.model.user.exceptions;

public class UserIntegrationException extends RuntimeException {

    private final UserIntegrationError error;

    public UserIntegrationException(UserIntegrationError error) {
        this.error = error;
    }

    public UserIntegrationError getError() {
        return error;
    }
}
