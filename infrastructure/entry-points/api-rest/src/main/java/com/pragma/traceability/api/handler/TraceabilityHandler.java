package com.pragma.traceability.api.handler;

import com.pragma.traceability.api.dto.request.CreateTraceabilityRequest;
import com.pragma.traceability.api.dto.response.EmployeeEfficiencyResponse;
import com.pragma.traceability.api.dto.response.OrderEfficiencyResponse;
import com.pragma.traceability.api.dto.response.TraceabilityResponse;
import com.pragma.traceability.api.mapper.request.TraceabilityRequestMapper;
import com.pragma.traceability.api.mapper.response.TraceabilityResponseMapper;
import com.pragma.traceability.model.traceability.Traceability;
import com.pragma.traceability.usecase.traceability.TraceabilityUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TraceabilityHandler {

    private final TraceabilityUseCase traceabilityUseCase;
    private final TraceabilityRequestMapper traceabilityRequestMapper;
    private final TraceabilityResponseMapper traceabilityResponseMapper;

    public void createTraceability(CreateTraceabilityRequest createTraceabilityRequest){
        Traceability traceability = traceabilityRequestMapper.toTraceability(createTraceabilityRequest);
        traceabilityUseCase.createTraceability(traceability);
    }

    public List<TraceabilityResponse> checkTraceability(Long userLoggedId, Long orderId){
        return traceabilityUseCase.checkTraceability(userLoggedId, orderId).stream()
                .map(traceabilityResponseMapper::toTraceabilityResponse)
                .toList();
    }

    public List<OrderEfficiencyResponse> checkOrderEfficiency() {
        return traceabilityResponseMapper.toOrderEfficiencyResponseList(traceabilityUseCase.getOrdersEfficiency());
    }

    public List<EmployeeEfficiencyResponse> checkEmployeeEfficiency(){
        return traceabilityResponseMapper.toEmployeeEfficiencyResponseList(traceabilityUseCase.getEmployeesEfficiency());
    }
}
