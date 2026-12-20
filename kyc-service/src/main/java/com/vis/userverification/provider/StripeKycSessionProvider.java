package com.vis.userverification.provider;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.vis.userverification.dto.request.KycSessionRequest;
import com.vis.userverification.dto.response.KycSessionProviderResponse;
import com.vis.userverification.dto.response.StripeVerificationSessionResponse;
import com.vis.userverification.enums.KycErrorCode;
import com.vis.userverification.enums.KycStatus;
import com.vis.userverification.exception.KycException;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@ConditionalOnProperty(name = "vis.kyc.provider", havingValue = "stripe")
public class StripeKycSessionProvider implements KycSessionProvider{

    private final RestClient restClient;

    public StripeKycSessionProvider(
        RestClient.Builder restClinetBuilder,
        @Value("${vis.stripe.base-url}") String baseUrl,
        @Value("${vis.stripe.secret-key}") String secretKey) {
            if (secretKey == null || secretKey.isBlank()) {
                throw new IllegalStateException("STRIPE_SECRET_KEY is missing");
            }
            this.restClient = restClinetBuilder
            .baseUrl(baseUrl)
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + secretKey)
            .build();
    }

    @Override
    public String getProviderName() {
        return "STRIPE";
    }

    @Override
    @CircuitBreaker(name = "kyc-service", fallbackMethod = "fallbackProcessKyc")
    public KycSessionProviderResponse createVerificationSession(KycSessionRequest request, String idempotencyKey) {

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("type", request.verificationType());
        form.add("related_customer", request.stripeCustomerId());
        form.add("provided_details[email]", request.email());
        form.add("metadata[case_id]", request.caseId());
        form.add("metadata[external_user_id]", request.externalUserId());

        if ("document".equals(request.verificationType())) {
            if (request.requireLiveCapture() != null) {
                form.add("options[document][require_live_capture]", String.valueOf(request.requireLiveCapture()));
            }
            if (request.requireMatchingSelfie() != null) {
                form.add("options[document][require_matching_selfie]", String.valueOf(request.requireMatchingSelfie()));
            }
        }
        if (StringUtils.hasText(request.returnUrl())) {
            form.add("return_url", request.returnUrl());
        }

        try {
            StripeVerificationSessionResponse response = restClient.post()
                    .uri("/v1/identity/verification_sessions")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .header("Idempotency-Key", idempotencyKey)
                    .body(form)
                    .retrieve()
                    .body(StripeVerificationSessionResponse.class);

            if (response == null) {
                throw new KycException(KycErrorCode.STRIPE_API_ERROR, "Empty response from Stripe Identity");
            }

            return new KycSessionProviderResponse(
                response.id(),
                response.url(),
                mapStatus(response.status())
        );
        } catch (HttpClientErrorException ex) {
            log.warn("Stripe rejected KYC session for caseId={}: {}", request.caseId(), ex.getResponseBodyAsString());
            throw new KycException(KycErrorCode.STRIPE_API_ERROR, "Stripe rejected KYC request: " + ex.getStatusCode(), ex);
        } catch (RestClientException ex) {
            log.error("Failed to reach Stripe Identity for caseId={}", request.caseId(), ex);
            throw new KycException(KycErrorCode.PROVIDER_UNAVAILABLE, "Unable to reach Stripe Identity", ex);
        }
    }

    public KycSessionProviderResponse fallbackProcessKyc(KycSessionRequest request, String idempotencyKey, Throwable ex) {
        if (ex instanceof KycException kycEx) {
            throw kycEx;
        }
        log.error("CircuitBreaker/Fallback triggered for caseId={}: {}", request.caseId(), ex.getMessage());
        throw new KycException(KycErrorCode.PROVIDER_UNAVAILABLE, "Stripe kyc service is temporarily unavailable", ex);
    }

    private KycStatus mapStatus(String stripeStatus) {
        return switch (stripeStatus) {
            case "verified" -> KycStatus.KYC_VERIFIED;
            case "canceled" -> KycStatus.KYC_FAILED;
            default -> KycStatus.KYC_PENDING;
        };
    }
        
}
