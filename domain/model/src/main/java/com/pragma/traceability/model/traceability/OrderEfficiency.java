package com.pragma.traceability.model.traceability;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class OrderEfficiency {

    private Long orderId;
    private Double durationMinutes;
}
