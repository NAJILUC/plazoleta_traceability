package com.pragma.traceability.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderEfficiencyResponse {

    private Long orderId;
    private Double durationMinutes;
}
