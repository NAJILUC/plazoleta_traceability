package com.pragma.traceability.api.config;

import com.pragma.traceability.api.dto.response.common.ErrorCode;
import com.pragma.traceability.api.dto.response.common.ErrorResponse;
import com.pragma.traceability.api.mapper.response.DomainErrorMapper;
import com.pragma.traceability.api.mapper.response.PlazoletaIntegrationErrorMapper;
import com.pragma.traceability.api.mapper.response.UserIntegrationErrorMapper;
import com.pragma.traceability.model.exceptions.DomainException;
import com.pragma.traceability.model.plazoleta.exceptions.PlazoletaIntegrationException;
import com.pragma.traceability.model.user.exceptions.UserIntegrationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {

    private final DomainErrorMapper domainErrorMapper;
    private final UserIntegrationErrorMapper userIntegrationErrorMapper;
    private final PlazoletaIntegrationErrorMapper plazoletaIntegrationErrorMapper;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        Map<String, String> fields = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        fields.putIfAbsent(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        ErrorCode errorCode = ErrorCode.INVALID_FIELDS;

        ErrorResponse response = new ErrorResponse(
                errorCode.getCode(),
                errorCode.getDescription(),
                fields
        );

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomainException(
            DomainException exception) {

        ErrorCode errorCode = domainErrorMapper.toErrorCode(
                exception.getError()
        );

        ErrorResponse response = new ErrorResponse(
                errorCode.getCode(),
                errorCode.getDescription()
        );

        log.warn("Error de dominio: {}", errorCode.getCode());

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(UserIntegrationException.class)
    public ResponseEntity<ErrorResponse> handleIntegrationException(
            UserIntegrationException exception) {

        ErrorCode errorCode = userIntegrationErrorMapper.toErrorCode(
                exception.getError()
        );

        ErrorResponse response = new ErrorResponse(
                errorCode.getCode(),
                errorCode.getDescription()
        );

        log.error("Error de integración: {}", errorCode.getCode());

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(PlazoletaIntegrationException.class)
    public ResponseEntity<ErrorResponse> handlePlazoletaIntegrationException(
            PlazoletaIntegrationException exception) {

        ErrorCode errorCode = plazoletaIntegrationErrorMapper.toErrorCode(
                exception.getError()
        );

        ErrorResponse response = new ErrorResponse(
                errorCode.getCode(),
                errorCode.getDescription()
        );

        log.error("Error de integración: {}", errorCode.getCode());

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(response);
    }
}
