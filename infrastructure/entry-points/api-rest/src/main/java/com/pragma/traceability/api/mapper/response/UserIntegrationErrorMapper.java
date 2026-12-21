package com.pragma.traceability.api.mapper.response;

import com.pragma.traceability.api.dto.response.common.ErrorCode;
import com.pragma.traceability.model.user.exceptions.UserIntegrationError;
import org.springframework.stereotype.Component;

@Component
public class UserIntegrationErrorMapper {

    public ErrorCode toErrorCode(UserIntegrationError error) {
        return switch (error) {
            case USER_SERVICE_UNAVAILABLE -> ErrorCode.USER_SERVICE_UNAVAILABLE;
            case USER_NOT_FOUND -> ErrorCode.USER_NOT_FOUND;
            case INVALID_USER_ID_AND_EMAIL -> ErrorCode.INVALID_USER_BY_ID_AND_EMAIL;
        };
    }
}
