package com.pragma.traceability.model.exceptions;

public enum DomainError {
    CLIENT_OR_EMPLOYEE_ID_REQUIRED,
    ONLY_ONE_ID,
    CLIENT_OR_EMPLOYEE_EMAIL_REQUIRED,
    ONLY_ONE_EMAIL,
    ORDER_TRACEABILITY_NOT_FOUND,
    INVALID_CREDENTIALS,
}