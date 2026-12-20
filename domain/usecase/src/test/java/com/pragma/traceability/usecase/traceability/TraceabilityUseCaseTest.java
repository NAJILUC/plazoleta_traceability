package com.pragma.traceability.usecase.traceability;

import com.pragma.traceability.model.exceptions.DomainError;
import com.pragma.traceability.model.exceptions.DomainException;
import com.pragma.traceability.model.traceability.Traceability;
import com.pragma.traceability.model.traceability.gateways.TraceabilityRepository;
import com.pragma.traceability.model.user.gateways.UserGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraceabilityUseCaseTest {

    @Mock
    private TraceabilityRepository traceabilityRepository;
    @Mock
    private UserGateway userGateway;

    @InjectMocks
    private TraceabilityUseCase traceabilityUseCase;

    private Traceability traceability;

    @BeforeEach
    void setUp() {
        traceability = Traceability.builder()
                .orderId(10L)
                .clientId(1L)
                .clientEmail("paco@email.com")
                .employeeId(null)
                .employeeEmail(null)
                .previousStatus("PENDIENTE")
                .newStatus("EN_PREPARACION")
                .build();
    }


    @Test
    void shouldCreateTraceabilitySuccessfullyForClient() {
        // Given
        Instant beforeExecution = Instant.now();

        // When
        traceabilityUseCase.createTraceability(traceability);

        // Then
        Instant afterExecution = Instant.now();

        assertNotNull(traceability.getDate());
        assertFalse(traceability.getDate().isBefore(beforeExecution));
        assertFalse(traceability.getDate().isAfter(afterExecution));
        verify(userGateway).validateUserByIdAndEmail(
                argThat(user ->
                        user.getUserId().equals(1L) &&
                                user.getUserEmail().equals("paco@email.com")
                )
        );
        verify(traceabilityRepository).save(traceability);
    }

    @Test
    void shouldCreateTraceabilitySuccessfullyForEmployee() {
        // Given
        traceability.setClientId(null);
        traceability.setClientEmail(null);
        traceability.setEmployeeId(2L);
        traceability.setEmployeeEmail("empleado@email.com");

        // When
        traceabilityUseCase.createTraceability(traceability);

        // Then
        assertNotNull(traceability.getDate());
        verify(userGateway).validateUserByIdAndEmail(
                argThat(user ->
                        user.getUserId().equals(2L) &&
                                user.getUserEmail().equals("empleado@email.com")
                )
        );

        verify(traceabilityRepository).save(traceability);
    }

    @Test
    void shouldThrowExceptionWhenClientOrEmployeeIdIsMissing() {
        // Given
        traceability.setClientId(null);
        traceability.setEmployeeId(null);

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> traceabilityUseCase.createTraceability(traceability)
        );

        assertEquals(
                DomainError.CLIENT_OR_EMPLOYEE_ID_REQUIRED,
                exception.getError()
        );

        verify(userGateway, never()).validateUserByIdAndEmail(any());
        verify(traceabilityRepository, never()).save(any(Traceability.class));
    }

    @Test
    void shouldThrowExceptionWhenBothClientAndEmployeeIdsAreProvided() {
        // Given
        traceability.setEmployeeId(2L);

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> traceabilityUseCase.createTraceability(traceability)
        );

        assertEquals(DomainError.ONLY_ONE_ID, exception.getError());
        verify(userGateway, never()).validateUserByIdAndEmail(any());
        verify(traceabilityRepository, never()).save(any(Traceability.class));
    }

    @Test
    void shouldThrowExceptionWhenClientOrEmployeeEmailIsMissing() {
        // Given
        traceability.setClientEmail(null);
        traceability.setEmployeeEmail(null);

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> traceabilityUseCase.createTraceability(traceability)
        );

        assertEquals(
                DomainError.CLIENT_OR_EMPLOYEE_EMAIL_REQUIRED,
                exception.getError()
        );

        verify(userGateway, never()).validateUserByIdAndEmail(any());
        verify(traceabilityRepository, never()).save(any(Traceability.class));
    }

    @Test
    void shouldThrowExceptionWhenBothClientAndEmployeeEmailsAreProvided() {
        // Given
        traceability.setEmployeeEmail("empleado@email.com");

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> traceabilityUseCase.createTraceability(traceability)
        );

        assertEquals(DomainError.ONLY_ONE_EMAIL, exception.getError());
        verify(userGateway, never()).validateUserByIdAndEmail(any());
        verify(traceabilityRepository, never()).save(any(Traceability.class));
    }

    @Test
    void shouldCheckTraceabilitySuccessfully() {
        // Given
        Traceability secondTraceability = Traceability.builder()
                .orderId(10L)
                .clientId(1L)
                .newStatus("LISTO")
                .build();
        List<Traceability> expected = List.of(traceability, secondTraceability);
        when(traceabilityRepository.checkTraceability(1L, 10L)).thenReturn(expected);

        // When
        List<Traceability> result =
                traceabilityUseCase.checkTraceability(1L, 10L);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expected, result);
        verify(traceabilityRepository).checkTraceability(1L, 10L);
    }

    @Test
    void shouldThrowExceptionWhenOrderTraceabilityDoesNotExist() {
        // Given
        when(traceabilityRepository.checkTraceability(1L, 10L)).thenReturn(List.of());

        // When & Then
        DomainException exception = assertThrows(
                DomainException.class,
                () -> traceabilityUseCase.checkTraceability(1L, 10L)
        );

        assertEquals(
                DomainError.ORDER_TRACEABILITY_NOT_FOUND,
                exception.getError()
        );
        verify(traceabilityRepository).checkTraceability(1L, 10L);
    }


}