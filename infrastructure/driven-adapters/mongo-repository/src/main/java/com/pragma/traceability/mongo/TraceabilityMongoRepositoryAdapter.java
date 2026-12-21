package com.pragma.traceability.mongo;

import com.pragma.traceability.model.traceability.Traceability;
import com.pragma.traceability.model.traceability.gateways.TraceabilityRepository;
import com.pragma.traceability.mongo.collection.TraceabilityCollection;
import com.pragma.traceability.mongo.helper.AdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TraceabilityMongoRepositoryAdapter extends AdapterOperations<Traceability, TraceabilityCollection, String, TraceabilityMongoDBRepository>
        implements TraceabilityRepository {

    public TraceabilityMongoRepositoryAdapter(TraceabilityMongoDBRepository repository, ObjectMapper mapper) {
        /**
         *  Could be use mapper.mapBuilder if your domain model implement builder pattern
         *  super(repository, mapper, d -> mapper.mapBuilder(d,ObjectModel.ObjectModelBuilder.class).build());
         *  Or using mapper.map with the class of the object model
         */
        super(repository, mapper, d -> mapper.map(d, Traceability.class));
    }

    @Override
    public List<Traceability> checkTraceability(Long clientId, Long orderId) {
        return repository.findByClientIdAndOrderIdOrderByDateAsc(clientId, orderId)
                .stream()
                .map(document -> mapper.map(document, Traceability.class))
                .toList();
    }

    @Override
    public List<Traceability> findByOrderIdIn(List<Long> orderIds) {
        return repository.findByOrderIdIn(orderIds).stream()
                .map(document -> mapper.map(document, Traceability.class))
                .toList();
    }
}
