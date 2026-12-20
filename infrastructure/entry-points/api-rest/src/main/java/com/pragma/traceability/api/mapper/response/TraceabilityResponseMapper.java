package com.pragma.traceability.api.mapper.response;

import com.pragma.traceability.api.dto.response.TraceabilityResponse;
import com.pragma.traceability.model.traceability.Traceability;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface TraceabilityResponseMapper {

    @Mapping(target = "date", expression = "java(formatDate(traceability.getDate()))")
    TraceabilityResponse toTraceabilityResponse(Traceability traceability);

    default String formatDate(Instant date) {
        if (date == null) {
            return "-";
        }
        return DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
                .withZone(ZoneId.of("America/Bogota"))
                .format(date);
    }
}
