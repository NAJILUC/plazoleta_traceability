package com.pragma.traceability.api.mapper.response;

import com.pragma.traceability.api.dto.response.common.ErrorCode;
import com.pragma.traceability.model.exceptions.DomainError;
import org.springframework.stereotype.Component;

@Component
public class DomainErrorMapper {

    public ErrorCode toErrorCode(DomainError error) {
        return switch (error) {
            case CLIENT_OR_EMPLOYEE_ID_REQUIRED -> ErrorCode.CLIENT_OR_EMPLOYEE_ID_REQUIRED;
            case ONLY_ONE_ID -> ErrorCode.ONLY_ONE_ID;
            case CLIENT_OR_EMPLOYEE_EMAIL_REQUIRED -> ErrorCode.CLIENT_OR_EMPLOYEE_EMAIL_REQUIRED;
            case ONLY_ONE_EMAIL -> ErrorCode.ONLY_ONE_EMAIL;
            case ORDER_TRACEABILITY_NOT_FOUND -> ErrorCode.ORDER_TRACEABILITY_NOT_FOUND;
            case INVALID_CREDENTIALS -> ErrorCode.INVALID_CREDENTIALS;
        };
    }
}
