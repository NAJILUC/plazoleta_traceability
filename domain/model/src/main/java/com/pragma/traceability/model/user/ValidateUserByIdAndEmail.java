package com.pragma.traceability.model.user;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ValidateUserByIdAndEmail {

    private Long userId;
    private String userEmail;
}
