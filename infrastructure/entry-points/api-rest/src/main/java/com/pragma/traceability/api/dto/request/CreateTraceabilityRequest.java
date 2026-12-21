package com.pragma.traceability.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateTraceabilityRequest {

    @NotNull(message = "Campo obligatorio")
    private Long orderId;
    @NotNull
    private Long clientId;
    @Email(message = "Debe ser un email valido")
    @NotBlank
    private String clientEmail;
    @NotBlank(message = "Campo obligatorio")
    private String previousStatus;
    @NotBlank(message = "Campo obligatorio")
    private String newStatus;
    private Long employeeId;
    private String employeeEmail;
}
