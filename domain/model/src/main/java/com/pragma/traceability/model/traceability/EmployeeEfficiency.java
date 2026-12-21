package com.pragma.traceability.model.traceability;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class EmployeeEfficiency {

    private Long employeeId;
    private Long orders;
    private Double avgMinutes;
}
