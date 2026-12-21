package com.pragma.traceability.model.traceability;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Traceability {

    private String id;
    private Long orderId;
    private Long clientId;
    private String clientEmail;
    private Instant date;
    private String previousStatus;
    private String newStatus;
    private Long employeeId;
    private String employeeEmail;
}
