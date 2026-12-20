package com.pragma.traceability.api.mapper.request;

import com.pragma.traceability.api.dto.request.CreateTraceabilityRequest;
import com.pragma.traceability.model.traceability.Traceability;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface TraceabilityRequestMapper {

    Traceability totraTraceability(CreateTraceabilityRequest createTraceabilityRequest);
}
