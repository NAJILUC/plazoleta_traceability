package com.pragma.traceability.consumer.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ValidateUserByIdAndEmailRequest {

    private Long userId;
    private String userEmail;

}
