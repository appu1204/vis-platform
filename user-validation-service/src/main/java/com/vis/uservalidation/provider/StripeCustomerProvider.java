package com.vis.uservalidation.provider;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.vis.uservalidation.dto.request.UserValidationRequest;
import com.vis.uservalidation.enums.ErrorCode;
import com.vis.uservalidation.exception.UserValidationException;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.JsonNode;


@Component
@ConditionalOnProperty(name = "vis.provider.mode", havingValue = "stripe")
@Slf4j
@RefreshScope
public class StripeCustomerProvider implements CustomerProvider{

    private final RestClient restClient;

    public StripeCustomerProvider(
        RestClient.Builder restClientBuilder,
        @Value("${vis.stripe.base-url}")String baseUrl,
        @Value("${vis.stripe.secret-key}")String secretKey) {
        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException("STRIPE_SECRET_KEY is missing");
        }
        this.restClient = restClientBuilder
            .baseUrl(baseUrl)
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + secretKey)
            .build();
    }

    @Override
    public String getProviderName() {
        return "STRIPE";
    }

    @Override
    @CircuitBreaker(name = "user-validation-service", fallbackMethod = "fallbackProcessUser")
    public String createCustomer(UserValidationRequest request) {
        MultiValueMap<String, String> formData = buildFormBody(request);
        String idempotencyKey = "create-customer-" + request.externalUserId();
        return callStripeCreateCustomer(formData, idempotencyKey);
    }

    public String fallbackProcessUser(UserValidationRequest request, Throwable t) {
        log.error("Fallback method called due to : {}", t.getMessage());

        if (t instanceof UserValidationException uve) {
            log.error("Rethrowing UserValidationException from fallback: {}", uve.getMessage());
            throw uve;
        }

        if (t instanceof HttpClientErrorException clientEx) {
            log.error(
                "Stripe 4xx error for externalUserId={}: status={}, body={}",
                request.externalUserId(),
                clientEx.getStatusCode(),
                clientEx.getResponseBodyAsString()
            );
    
            throw new UserValidationException(
                ErrorCode.PROVIDER_ERROR,
                "Stripe rejected customer creation request",
                clientEx
            );
        }

        if (t instanceof CallNotPermittedException) {
            log.warn("Circuit breaker [user-validation-service] is OPEN; externalUserId={}",
            request.externalUserId());
        }
    
        log.error(
            "Returning fallback error for Stripe customer creation. externalUserId={}",
            request.externalUserId()
        );

        throw new UserValidationException(
            ErrorCode.PROVIDER_UNAVAILABLE,
            ErrorCode.PROVIDER_UNAVAILABLE.getDefaultMessage(),
            t
        );
    }

    private String callStripeCreateCustomer(MultiValueMap<String, String> formData, String idempotencyKey) {
        JsonNode response = restClient.post()
            .uri("/v1/customers")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .header("Idempotency-Key", idempotencyKey)
            .body(formData)
            .retrieve()
            .body(JsonNode.class);

        if (response == null || !response.hasNonNull("id")) {
            throw new UserValidationException(ErrorCode.PROVIDER_ERROR, "Stripe response missing customer id");
        }
        return response.get("id").asText();
    }

    private MultiValueMap<String, String> buildFormBody(UserValidationRequest request) {

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("name", request.fullName());
        form.add("email", request.email());
        form.add("phone", request.phone());
        form.add("metadata[external_user_id]", request.externalUserId());
        form.add("address[city]", request.address().city());
        form.add("address[country]", request.address().country());
        form.add("address[line1]", request.address().line1());
        form.add("address[postal_code]", request.address().postalCode());
        form.add("address[state]", request.address().state());

        return form;
    }
}
