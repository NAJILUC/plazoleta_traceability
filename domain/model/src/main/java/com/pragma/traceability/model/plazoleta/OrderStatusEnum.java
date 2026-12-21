package com.pragma.traceability.model.plazoleta;

import java.util.Arrays;
import java.util.List;

public enum OrderStatusEnum {
    PENDING("PENDIENTE"),
    IN_PREPARATION("EN_PREPARACION"),
    READY("LISTO"),
    DELIVERED("ENTREGADO"),
    CANCELLED("CANCELADO");

    private final String name;

    OrderStatusEnum(String name) {
        this.name = name;
    }

    public static OrderStatusEnum fromName(String statusName) {
        return Arrays.stream(values())
                .filter(status -> status.getName().equalsIgnoreCase(statusName))
                .findFirst()
                .orElse(null);
    }

    public static List<String> getAllOrderStatusNames() {
        return Arrays.stream(values())
                .map(OrderStatusEnum::getName)
                .toList();
    }

    public String getName() {
        return name;
    }
}
