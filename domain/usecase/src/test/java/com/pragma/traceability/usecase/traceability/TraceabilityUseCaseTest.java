package com.pragma.traceability.usecase.traceability;

import com.pragma.traceability.model.exceptions.DomainError;
import com.pragma.traceability.model.exceptions.DomainException;
import com.pragma.traceability.model.plazoleta.OrderEmployee;
import com.pragma.traceability.model.plazoleta.OrderStatusEnum;
import com.pragma.traceability.model.plazoleta.gateways.PlazoletaGateway;
import com.pragma.traceability.model.traceability.EmployeeEfficiency;
import com.pragma.traceability.model.traceability.OrderEfficiency;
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
    @Mock
    private PlazoletaGateway plazoletaGateway;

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

    @Test
    void shouldNotSaveTraceabilityWhenUserValidationFails() {
        // Given
        doThrow(new RuntimeException("User service unavailable"))
                .when(userGateway)
                .validateUserByIdAndEmail(any());

        // When & Then
        assertThrows(
                RuntimeException.class,
                () -> traceabilityUseCase.createTraceability(traceability)
        );
        verify(userGateway).validateUserByIdAndEmail(any());
        verify(traceabilityRepository, never()).save(any(Traceability.class));
    }

    @Test
    void shouldReturnEmptyListWhenThereAreNoDeliveredOrders() {
        // Given
        when(plazoletaGateway.findOrderEmployee()).thenReturn(List.of());

        // When
        List<OrderEfficiency> result = traceabilityUseCase.getOrdersEfficiency();

        // Then
        assertTrue(result.isEmpty());
        verify(plazoletaGateway).findOrderEmployee();
        verifyNoInteractions(traceabilityRepository);
    }

    @Test
    void shouldCalculateAndSortOrdersEfficiency() {
        // Given
        Instant order101Created = Instant.parse("2026-12-21T10:00:00Z");
        Instant order101Delivered = Instant.parse("2026-12-21T11:00:00Z");
        Instant order102Created = Instant.parse("2026-12-21T10:00:00Z");
        Instant order102Delivered = Instant.parse("2026-12-21T11:30:00Z");
        List<OrderEmployee> orders = List.of(
                OrderEmployee.builder()
                        .orderId(102L)
                        .employeeId(20L)
                        .build(),
                OrderEmployee.builder()
                        .orderId(101L)
                        .employeeId(10L)
                        .build()
        );

        List<Traceability> traceabilities = List.of(
                createTraceability(102L, OrderStatusEnum.PENDING.getName(), order102Created),
                createTraceability(102L, OrderStatusEnum.DELIVERED.getName(), order102Delivered),
                createTraceability(101L, OrderStatusEnum.PENDING.getName(), order101Created),
                createTraceability(101L, OrderStatusEnum.DELIVERED.getName(), order101Delivered)
        );
        when(plazoletaGateway.findOrderEmployee()).thenReturn(orders);
        when(traceabilityRepository.findByOrderIdIn(List.of(102L, 101L))).thenReturn(traceabilities);

        // When
        List<OrderEfficiency> result =
                traceabilityUseCase.getOrdersEfficiency();

        // Then
        assertEquals(2, result.size());
        assertEquals(101L, result.get(0).getOrderId());
        assertEquals(60.0, result.get(0).getDurationMinutes());
        assertEquals(102L, result.get(1).getOrderId());
        assertEquals(90.0, result.get(1).getDurationMinutes());
        verify(plazoletaGateway).findOrderEmployee();
        verify(traceabilityRepository).findByOrderIdIn(List.of(102L, 101L));
    }

    @Test
    void shouldExcludeOrdersWithoutCompleteTraceability() {
        // Given
        Long orderId = 101L;
        Instant createdAt = Instant.parse("2026-12-21T10:00:00Z");
        List<OrderEmployee> orders = List.of(
                OrderEmployee.builder()
                        .orderId(orderId)
                        .employeeId(10L)
                        .build()
        );
        List<Traceability> traceabilities = List.of(
                createTraceability(
                        orderId,
                        OrderStatusEnum.PENDING.getName(),
                        createdAt
                )
        );
        when(plazoletaGateway.findOrderEmployee()).thenReturn(orders);
        when(traceabilityRepository.findByOrderIdIn(List.of(orderId))).thenReturn(traceabilities);

        // When
        List<OrderEfficiency> result =
                traceabilityUseCase.getOrdersEfficiency();

        // Then
        assertTrue(result.isEmpty());
        verify(traceabilityRepository).findByOrderIdIn(List.of(orderId));
    }

    @Test
    void shouldReturnEmptyListWhenThereAreNoDeliveredOrdersForEmployees() {
        // Given
        when(plazoletaGateway.findOrderEmployee()).thenReturn(List.of());

        // When
        List<EmployeeEfficiency> result =
                traceabilityUseCase.getEmployeesEfficiency();

        // Then
        assertTrue(result.isEmpty());
        verify(plazoletaGateway).findOrderEmployee();
        verifyNoInteractions(traceabilityRepository);
    }

    @Test
    void shouldCalculateAndSortEmployeesEfficiency() {
        // Given
        List<OrderEmployee> orders = List.of(
                createOrderEmployee(101L, 10L),
                createOrderEmployee(102L, 10L),
                createOrderEmployee(103L, 20L),
                createOrderEmployee(104L, 20L)
        );
        List<Traceability> traceabilities = List.of(
                createTraceability(101L, OrderStatusEnum.PENDING.getName(),
                        Instant.parse("2026-12-21T10:00:00Z")),
                createTraceability(101L, OrderStatusEnum.DELIVERED.getName(),
                        Instant.parse("2026-12-21T11:00:00Z")),
                createTraceability(102L, OrderStatusEnum.PENDING.getName(),
                        Instant.parse("2026-12-21T10:00:00Z")),
                createTraceability(102L, OrderStatusEnum.DELIVERED.getName(),
                        Instant.parse("2026-12-21T10:30:00Z")),
                createTraceability(103L, OrderStatusEnum.PENDING.getName(),
                        Instant.parse("2026-12-21T10:00:00Z")),
                createTraceability(103L, OrderStatusEnum.DELIVERED.getName(),
                        Instant.parse("2026-12-21T10:20:00Z")),
                createTraceability(104L, OrderStatusEnum.PENDING.getName(),
                        Instant.parse("2026-12-21T10:00:00Z")),
                createTraceability(104L, OrderStatusEnum.DELIVERED.getName(),
                        Instant.parse("2026-12-21T10:40:00Z"))
        );
        when(plazoletaGateway.findOrderEmployee()).thenReturn(orders);
        when(traceabilityRepository.findByOrderIdIn(List.of(101L, 102L, 103L, 104L))).thenReturn(traceabilities);

        // When
        List<EmployeeEfficiency> result = traceabilityUseCase.getEmployeesEfficiency();

        // Then
        assertEquals(2, result.size());
        assertEquals(20L, result.get(0).getEmployeeId());
        assertEquals(2L, result.get(0).getOrders());
        assertEquals(30.0, result.get(0).getAvgMinutes());
        assertEquals(10L, result.get(1).getEmployeeId());
        assertEquals(2L, result.get(1).getOrders());
        assertEquals(45.0, result.get(1).getAvgMinutes());
        verify(plazoletaGateway).findOrderEmployee();
        verify(traceabilityRepository).findByOrderIdIn(List.of(101L, 102L, 103L, 104L));
    }

    @Test
    void shouldExcludeOrdersWithoutEmployeeId() {
        // Given
        List<OrderEmployee> orders = List.of(
                createOrderEmployee(101L, 10L),
                createOrderEmployee(102L, null)
        );
        List<Traceability> traceabilities = List.of(
                createTraceability(101L, OrderStatusEnum.PENDING.getName(),
                        Instant.parse("2026-12-21T10:00:00Z")),
                createTraceability(101L, OrderStatusEnum.DELIVERED.getName(),
                        Instant.parse("2026-12-21T11:00:00Z")),
                createTraceability(102L, OrderStatusEnum.PENDING.getName(),
                        Instant.parse("2026-12-21T10:00:00Z")),
                createTraceability(102L, OrderStatusEnum.DELIVERED.getName(),
                        Instant.parse("2026-12-21T12:00:00Z"))
        );
        when(plazoletaGateway.findOrderEmployee()).thenReturn(orders);
        when(traceabilityRepository.findByOrderIdIn(List.of(101L, 102L))).thenReturn(traceabilities);

        // When
        List<EmployeeEfficiency> result =
                traceabilityUseCase.getEmployeesEfficiency();

        // Then
        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getEmployeeId());
        assertEquals(1L, result.get(0).getOrders());
        assertEquals(60.0, result.get(0).getAvgMinutes());
    }

    private OrderEmployee createOrderEmployee(Long orderId, Long employeeId) {
        return OrderEmployee.builder()
                .orderId(orderId)
                .employeeId(employeeId)
                .build();
    }

    private Traceability createTraceability(Long orderId, String newStatus, Instant date) {
        return Traceability.builder()
                .orderId(orderId)
                .newStatus(newStatus)
                .date(date)
                .build();
    }
}