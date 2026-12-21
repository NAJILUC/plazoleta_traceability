package com.pragma.traceability.api.rest;

import com.pragma.traceability.api.dto.request.CreateTraceabilityRequest;
import com.pragma.traceability.api.dto.response.TraceabilityResponse;
import com.pragma.traceability.api.handler.TraceabilityHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(value = "/traceabilities", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class TraceabilityController {

    private final TraceabilityHandler traceabilityHandler;

    @Operation(summary = "Create a new traceability")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Order created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid user"
            )
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('Cliente', 'Empleado')")
    public ResponseEntity<Void> createTraceability(@Valid @RequestBody CreateTraceabilityRequest createTraceabilityRequest) {
        traceabilityHandler.createTraceability(createTraceabilityRequest);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Check traceability")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Traceability by order"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            )
    })
    @GetMapping("/{orderId}/traceability")
    @PreAuthorize("hasRole('Cliente')")
    public ResponseEntity<List<TraceabilityResponse>> checkTraceability(@PathVariable("orderId") Long orderId, @AuthenticationPrincipal Jwt jwt) {
        Long userLoggedId = jwt.getClaim("userId");
        List<TraceabilityResponse> traceabilityResponses = traceabilityHandler.checkTraceability(userLoggedId, orderId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(traceabilityResponses);
    }
}
