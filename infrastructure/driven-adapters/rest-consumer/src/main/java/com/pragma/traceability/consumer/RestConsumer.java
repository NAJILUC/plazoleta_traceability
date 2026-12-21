package com.pragma.traceability.consumer;

import com.pragma.traceability.consumer.dto.request.ValidateUserByIdAndEmailRequest;
import com.pragma.traceability.consumer.mapper.request.ValidateUserByIdAndEmailMapper;
import com.pragma.traceability.model.exceptions.DomainError;
import com.pragma.traceability.model.exceptions.DomainException;
import com.pragma.traceability.model.user.ValidateUserByIdAndEmail;
import com.pragma.traceability.model.user.exceptions.UserIntegrationError;
import com.pragma.traceability.model.user.exceptions.UserIntegrationException;
import com.pragma.traceability.model.user.gateways.UserGateway;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class RestConsumer implements UserGateway {
    private final RestClient restClient;
    private final ValidateUserByIdAndEmailMapper validateUserByIdAndEmailMapper;

    public RestConsumer(@Qualifier("getRestClient") RestClient restClient, ValidateUserByIdAndEmailMapper validateUserByIdAndEmailMapper) {
        this.restClient = restClient;
        this.validateUserByIdAndEmailMapper = validateUserByIdAndEmailMapper;
    }

    @Override
    @CircuitBreaker(name = "userService")
    public void validateUserByIdAndEmail(ValidateUserByIdAndEmail validateUserByIdAndEmail) {
        try {
            String token = getCurrentToken();
            ValidateUserByIdAndEmailRequest validateUserByIdAndEmailRequest = validateUserByIdAndEmailMapper.toRequest(validateUserByIdAndEmail);
            restClient
                    .post()
                    .uri("users/validate-user")
                    .body(validateUserByIdAndEmailRequest)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException exception) {

            int status = exception.getStatusCode().value();

            if (status == 400) {
                throw new UserIntegrationException(UserIntegrationError.INVALID_USER_ID_AND_EMAIL);
            }
            if (status == 404) {
                throw new UserIntegrationException(UserIntegrationError.USER_NOT_FOUND);
            }
            if (status == 401 || status == 403) {
                throw new DomainException(DomainError.INVALID_CREDENTIALS);
            }
            if (exception.getStatusCode().is5xxServerError()) {
                throw new UserIntegrationException(UserIntegrationError.USER_SERVICE_UNAVAILABLE);
            }

            throw exception;

        } catch (ResourceAccessException exception) {
            throw new UserIntegrationException(UserIntegrationError.USER_SERVICE_UNAVAILABLE);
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
