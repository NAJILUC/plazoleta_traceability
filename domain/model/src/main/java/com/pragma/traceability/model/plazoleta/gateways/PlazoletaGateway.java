package com.pragma.traceability.model.plazoleta.gateways;

import com.pragma.traceability.model.plazoleta.OrderEmployee;

import java.util.List;

public interface PlazoletaGateway {

    List<OrderEmployee> findOrderEmployee();
}
