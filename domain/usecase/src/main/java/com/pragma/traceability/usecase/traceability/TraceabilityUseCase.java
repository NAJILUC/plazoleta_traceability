package com.pragma.traceability.usecase.traceability;

import com.pragma.traceability.model.exceptions.DomainError;
import com.pragma.traceability.model.exceptions.DomainException;
import com.pragma.traceability.model.traceability.Traceability;
import com.pragma.traceability.model.traceability.gateways.TraceabilityRepository;
import com.pragma.traceability.model.user.ValidateUserByIdAndEmail;
import com.pragma.traceability.model.user.gateways.UserGateway;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.List;

@RequiredArgsConstructor
public class TraceabilityUseCase {

    private final TraceabilityRepository traceabilityRepository;
    private final UserGateway userGateway;

    public void createTraceability(Traceability traceability) {
        traceability.setDate(Instant.now());
        validateIdAndEmailFields(traceability);
        traceabilityRepository.save(traceability);
    }

    private void validateIdAndEmailFields(Traceability traceability) {
        if (traceability.getClientId() == null && traceability.getEmployeeId() == null) {
            throw new DomainException(DomainError.CLIENT_OR_EMPLOYEE_ID_REQUIRED);
        }
        if (traceability.getClientId() != null && traceability.getEmployeeId() != null) {
            throw new DomainException(DomainError.ONLY_ONE_ID);
        }
        if (traceability.getClientEmail() == null && traceability.getEmployeeEmail() == null) {
            throw new DomainException(DomainError.CLIENT_OR_EMPLOYEE_EMAIL_REQUIRED);
        }
        if (traceability.getClientEmail() != null && traceability.getEmployeeEmail() != null) {
            throw new DomainException(DomainError.ONLY_ONE_EMAIL);
        }
        ValidateUserByIdAndEmail validateUserByIdAndEmail = ValidateUserByIdAndEmail.builder()
                .userEmail(traceability.getClientEmail() != null ? traceability.getClientEmail() : traceability.getEmployeeEmail())
                .userId(traceability.getClientId() != null ? traceability.getClientId() : traceability.getEmployeeId())
                .build();
        userGateway.validateUserByIdAndEmail(validateUserByIdAndEmail);
    }

    public List<Traceability> checkTraceability(Long clientId, Long order) {
        List<Traceability> traceability = traceabilityRepository.checkTraceability(clientId, order);
        if (traceability.isEmpty()) {
            throw new DomainException(DomainError.ORDER_TRACEABILITY_NOT_FOUND);
        }
        return traceability;
    }
}
