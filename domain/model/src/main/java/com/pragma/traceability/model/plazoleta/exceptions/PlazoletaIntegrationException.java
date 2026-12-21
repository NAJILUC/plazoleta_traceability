package com.pragma.traceability.model.plazoleta.exceptions;

public class PlazoletaIntegrationException extends RuntimeException {

    private final PlazoletaIntegrationError error;

    public PlazoletaIntegrationException(PlazoletaIntegrationError error) {
        this.error = error;
    }

    public PlazoletaIntegrationError getError() {
        return error;
    }
}
