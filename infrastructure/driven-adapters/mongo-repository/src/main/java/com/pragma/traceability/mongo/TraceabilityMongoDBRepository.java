package com.pragma.traceability.mongo;

import com.pragma.traceability.mongo.collection.TraceabilityCollection;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

import java.util.List;

public interface TraceabilityMongoDBRepository extends MongoRepository<TraceabilityCollection, String>, QueryByExampleExecutor<TraceabilityCollection> {

    List<TraceabilityCollection> findByClientIdAndOrderIdOrderByDateAsc(Long clientId, Long orderId);

    List<TraceabilityCollection> findByOrderIdIn(List<Long> orderIds);
}
