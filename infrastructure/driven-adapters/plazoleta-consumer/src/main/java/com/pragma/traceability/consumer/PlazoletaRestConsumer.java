package com.pragma.traceability.consumer;

import com.pragma.traceability.consumer.dto.response.OrderEmployeeResponse;
import com.pragma.traceability.model.exceptions.DomainError;
import com.pragma.traceability.model.exceptions.DomainException;
import com.pragma.traceability.model.plazoleta.OrderEmployee;
import com.pragma.traceability.model.plazoleta.exceptions.PlazoletaIntegrationError;
import com.pragma.traceability.model.plazoleta.exceptions.PlazoletaIntegrationException;
import com.pragma.traceability.model.plazoleta.gateways.PlazoletaGateway;
import com.pragma.traceability.model.user.exceptions.UserIntegrationError;
import com.pragma.traceability.model.user.exceptions.UserIntegrationException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;

@Service
public class PlazoletaRestConsumer implements PlazoletaGateway {

    private final RestClient restClient;

    public PlazoletaRestConsumer(@Qualifier("getPlazoletaRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    @CircuitBreaker(name = "plazoletaService")
    public List<OrderEmployee> findOrderEmployee() {
        try {
            String token = getCurrentToken();
            List<OrderEmployeeResponse> response = restClient
                    .get()
                    .uri("orders/delivered")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (response == null || response.isEmpty()) {
                return List.of();
            }

            return response.stream()
                    .map(order -> OrderEmployee.builder()
                            .orderId(order.getOrderId())
                            .employeeId(order.getEmployeeId())
                            .build())
                    .toList();

        } catch (RestClientResponseException exception) {

            int status = exception.getStatusCode().value();

            if (status == 404) {
                throw new PlazoletaIntegrationException(PlazoletaIntegrationError.USER_HAS_NOT_RESTAURANT);
            }
            if (status == 401 || status == 403) {
                throw new DomainException(DomainError.INVALID_CREDENTIALS);
            }
            if (exception.getStatusCode().is5xxServerError()) {
                throw new PlazoletaIntegrationException(PlazoletaIntegrationError.PLAZOLETA_SERVICE_UNAVAILABLE);
            }

            throw exception;

        } catch (ResourceAccessException exception) {
            throw new PlazoletaIntegrationException(PlazoletaIntegrationError.PLAZOLETA_SERVICE_UNAVAILABLE);
        }
    }

    private String getCurrentToken() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new IllegalStateException("No valid JWT found in security context");
        }

        return jwtAuthentication.getToken().getTokenValue();
    }
}
