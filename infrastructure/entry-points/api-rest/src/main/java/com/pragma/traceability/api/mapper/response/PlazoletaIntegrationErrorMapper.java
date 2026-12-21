package com.pragma.traceability.api.mapper.response;

import com.pragma.traceability.api.dto.response.common.ErrorCode;
import com.pragma.traceability.model.plazoleta.exceptions.PlazoletaIntegrationError;
import com.pragma.traceability.model.user.exceptions.UserIntegrationError;
import org.springframework.stereotype.Component;

@Component
public class PlazoletaIntegrationErrorMapper {

    public ErrorCode toErrorCode(PlazoletaIntegrationError error) {
        return switch (error) {
            case USER_HAS_NOT_RESTAURANT -> ErrorCode.USER_SERVICE_UNAVAILABLE;
            case PLAZOLETA_SERVICE_UNAVAILABLE -> ErrorCode.PLAZOLETA_SERVICE_UNAVAILABLE;
        };
    }
}
