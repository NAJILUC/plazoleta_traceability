package com.pragma.traceability.consumer.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderEmployeeResponse {

    private Long orderId;
    private Long employeeId;
}
