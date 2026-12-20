package com.pragma.traceability.consumer.mapper.request;

import com.pragma.traceability.consumer.dto.request.ValidateUserByIdAndEmailRequest;
import com.pragma.traceability.model.user.ValidateUserByIdAndEmail;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ValidateUserByIdAndEmailMapper {

    ValidateUserByIdAndEmailRequest toRequest(ValidateUserByIdAndEmail validateUserByIdAndEmail);
}
