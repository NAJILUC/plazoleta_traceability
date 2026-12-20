package com.pragma.traceability.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class TraceabilityResponse {

    private String id;
    private Long orderId;
    private Long clientId;
    private String clientEmail;
    private String date;
    private String previousStatus;
    private String newStatus;
    private Long employeeId;
    private String employeeEmail;
}
