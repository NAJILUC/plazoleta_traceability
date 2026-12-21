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
import com.pragma.traceability.model.user.ValidateUserByIdAndEmail;
import com.pragma.traceability.model.user.gateways.UserGateway;
import lombok.RequiredArgsConstructor;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class TraceabilityUseCase {

    private final TraceabilityRepository traceabilityRepository;
    private final UserGateway userGateway;
    private final PlazoletaGateway plazoletaGateway;

    public void createTraceability(Traceability traceability) {
        validateIdAndEmailFields(traceability);
        traceability.setDate(Instant.now());
        traceabilityRepository.save(traceability);
    }

    private void validateIdAndEmailFields(Traceability traceability) {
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

    public List<OrderEfficiency> getOrdersEfficiency() {
        List<OrderEmployee> orders = getDeliveredOrders();
        if (orders.isEmpty()) {
            return List.of();
        }
        Map<Long, Double> durationByOrder = getDurationByOrder(orders);
        return orders.stream()
                .filter(order -> durationByOrder.containsKey(order.getOrderId()))
                .map(order -> OrderEfficiency.builder()
                        .orderId(order.getOrderId())
                        .durationMinutes(durationByOrder.get(order.getOrderId()))
                        .build())
                .sorted(Comparator.comparing(OrderEfficiency::getOrderId))
                .toList();
    }

    public List<EmployeeEfficiency> getEmployeesEfficiency() {
        List<OrderEmployee> orders = getDeliveredOrders();
        if (orders.isEmpty()) {
            return List.of();
        }
        Map<Long, Double> durationByOrder = getDurationByOrder(orders);
        Map<Long, List<Double>> durationsByEmployee = orders.stream()
                .filter(order -> order.getEmployeeId() != null)
                .filter(order -> durationByOrder.containsKey(order.getOrderId()))
                .collect(Collectors.groupingBy(
                        OrderEmployee::getEmployeeId,
                        Collectors.mapping(
                                order -> durationByOrder.get(order.getOrderId()),
                                Collectors.toList()
                        )
                ));

        return durationsByEmployee.entrySet().stream()
                .map(entry -> EmployeeEfficiency.builder()
                        .employeeId(entry.getKey())
                        .orders((long) entry.getValue().size())
                        .avgMinutes(entry.getValue().stream()
                                .mapToDouble(Double::doubleValue)
                                .average()
                                .orElse(0))
                        .build())
                .sorted(Comparator.comparing(EmployeeEfficiency::getAvgMinutes))
                .toList();
    }

    private Map<Long, Double> getDurationByOrder(List<OrderEmployee> orders) {
        List<Long> orderIds = orders.stream()
                .map(OrderEmployee::getOrderId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (orderIds.isEmpty()) {
            return Map.of();
        }
        List<Traceability> traceabilities = traceabilityRepository.findByOrderIdIn(orderIds);
        Map<Long, List<Traceability>> traceabilityByOrder = traceabilities.stream()
                .collect(Collectors.groupingBy(Traceability::getOrderId));

        return traceabilityByOrder.entrySet().stream()
                .map(entry -> {
                    Instant createdAt = entry.getValue().stream()
                            .filter(traceability ->
                                    OrderStatusEnum.PENDING.getName().equals(traceability.getNewStatus()))
                            .map(Traceability::getDate)
                            .filter(Objects::nonNull)
                            .min(Comparator.naturalOrder())
                            .orElse(null);

                    Instant deliveredAt = entry.getValue().stream()
                            .filter(traceability ->
                                    OrderStatusEnum.DELIVERED.getName().equals(traceability.getNewStatus()))
                            .map(Traceability::getDate)
                            .filter(Objects::nonNull)
                            .max(Comparator.naturalOrder())
                            .orElse(null);

                    if (createdAt == null || deliveredAt == null || deliveredAt.isBefore(createdAt)) {
                        return null;
                    }

                    double durationMinutes = Duration.between(createdAt, deliveredAt).toMillis() / 60000.0;

                    return Map.entry(entry.getKey(), durationMinutes);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
    }

    private List<OrderEmployee> getDeliveredOrders() {
        List<OrderEmployee> orders = plazoletaGateway.findOrderEmployee();
        return orders == null ? List.of() : orders;
    }
}
