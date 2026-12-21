package com.pragma.traceability.consumer.mapper.response;

import com.pragma.traceability.consumer.dto.response.OrderEmployeeResponse;
import com.pragma.traceability.model.plazoleta.OrderEmployee;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface OrderEmployeeMapper {

    OrderEmployee toRequest(OrderEmployeeResponse orderEmployeeResponse);
}
