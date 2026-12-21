package com.pragma.traceability.model.traceability.gateways;

import com.pragma.traceability.model.traceability.Traceability;

import java.util.List;

public interface TraceabilityRepository {

    Traceability save(Traceability traceability);

    List<Traceability> checkTraceability(Long clientId, Long orderId);

    List<Traceability> findByOrderIdIn(List<Long> orderIds);
}
