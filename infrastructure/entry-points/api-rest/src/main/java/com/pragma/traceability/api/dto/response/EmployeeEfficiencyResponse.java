package com.pragma.traceability.api.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeEfficiencyResponse {

    private Long employeeId;
    private Long orders;
    private Double avgMinutes;
}
