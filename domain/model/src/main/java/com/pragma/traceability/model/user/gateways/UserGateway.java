package com.pragma.traceability.model.user.gateways;

import com.pragma.traceability.model.user.ValidateUserByIdAndEmail;

public interface UserGateway {

    void validateUserByIdAndEmail(ValidateUserByIdAndEmail validateUserByIdAndEmail);

}
