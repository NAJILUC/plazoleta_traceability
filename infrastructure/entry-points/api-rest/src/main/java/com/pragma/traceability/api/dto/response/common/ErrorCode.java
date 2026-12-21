package com.pragma.traceability.api.dto.response.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // VALIDATION
    CLIENT_OR_EMPLOYEE_ID_REQUIRED("GE01", "Ingrese el ID del cliente o del empleado", HttpStatus.BAD_REQUEST),
    ONLY_ONE_ID("GE02", "Solo se permite el ID del cliente o del empleado, no los dos", HttpStatus.BAD_REQUEST),
    CLIENT_OR_EMPLOYEE_EMAIL_REQUIRED("GE03", "Ingrese el email del cliente o del empleado", HttpStatus.BAD_REQUEST),
    ONLY_ONE_EMAIL("GE04", "Solo se permite el EMAIL del cliente o del empleado, no los dos", HttpStatus.BAD_REQUEST),
    ORDER_TRACEABILITY_NOT_FOUND("GE05", "No se encontro trazabilidad", HttpStatus.NOT_FOUND),

    // USERS
    INVALID_USER("US08", "El ID y correo del usuario no coinciden", HttpStatus.BAD_REQUEST),

    //GENERIC
    INVALID_FIELDS("GE01", "Campos inválidos", HttpStatus.BAD_REQUEST),

    // SECURITY
    INVALID_CREDENTIALS("SE01", "Credenciales inválidas", HttpStatus.UNAUTHORIZED),
    ACCESS_DENIED("SE02", "No tienes permisos para realizar esta operación", HttpStatus.FORBIDDEN),
    AUTHENTICATION_REQUIRED("SE03", "Se requiere una autenticación válida", HttpStatus.UNAUTHORIZED),

    // EXTERNAL
    USER_SERVICE_UNAVAILABLE("EX01", "Servicio de usuarios no disponible", HttpStatus.SERVICE_UNAVAILABLE),
    USER_NOT_FOUND("US04", "El usuario no se encontró", HttpStatus.NOT_FOUND),
    INVALID_USER_BY_ID_AND_EMAIL("US08", "El ID y correo del usuario no coinciden", HttpStatus.BAD_REQUEST),
    USER_HAS_NOT_RESTAURANT("RE02", "El usuario no tiene restaurante asignado", HttpStatus.NOT_FOUND),
    PLAZOLETA_SERVICE_UNAVAILABLE("EX02", "Servicio de plazoleta no disponible", HttpStatus.NOT_FOUND),
    ;

    private final String code;
    private final String description;
    private final HttpStatus httpStatus;
}
