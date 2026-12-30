package com.vis.userverification.provider;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.context.config.annotation.RefreshScope;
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
import com.vis.userverification.dto.response.KycSyncProviderResponse;
import com.vis.userverification.dto.response.StripeVerificationSessionResponse;
import com.vis.userverification.enums.KycErrorCode;
import com.vis.userverification.enums.KycStatus;
import com.vis.userverification.exception.KycException;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@ConditionalOnProperty(name = "vis.kyc.provider", havingValue = "stripe")
@RefreshScope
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

    // -------------------------------------- for verification status -------------------------------------
    /**
     * again calling external provider so that get the status of the verification
     * after click that kycUrl stripe get that data that was given by the user and then it process and update that
     * verificaiton_session status
     * so that now we can get that verification_session status and give to the next process of validation 
     * as of now this will be done manually but later this things will be called internally by kafka event 
     * GET  /v1/identity/verification_sessions/:id (STRIPE_SYSTEM)
     */
    
    @Override
    @CircuitBreaker(name = "kyc-service", fallbackMethod = "fallbackFetchKyc")
    public KycSyncProviderResponse fetchVerificationSession(String providerSessionId) {
        try 
        {
            StripeVerificationSessionResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                        .path("v1/identity/verification_sessions/{id}")
                        .queryParam("expand[]", "verified_outputs")
                        .build(providerSessionId)
                    )
                    .retrieve()
                    .body(StripeVerificationSessionResponse.class);

            if (response == null) {
                throw new KycException(KycErrorCode.STRIPE_API_ERROR, "Empty response from Stripe Identity");
            }

            KycStatus kycStatus = fetchStatus(response); 

            String firstName = null, lastName = null, dob = null, country = null;
            if (response.verified_outputs() != null) {

                firstName = response.verified_outputs().first_name();
                lastName = response.verified_outputs().last_name();
            
                if (response.verified_outputs().dob() != null 
                        && response.verified_outputs().dob().year() != null
                        && response.verified_outputs().dob().day() != null
                        && response.verified_outputs().dob().month() != null) {
                    dob = String.format("%04d-%02d-%02d",
                        response.verified_outputs().dob().year(),
                        response.verified_outputs().dob().month(),
                        response.verified_outputs().dob().day()
                    );
                }
                if (response.verified_outputs().address() != null) {
                    country = response.verified_outputs().address().country();
                }
            }
            String failureCode = response.last_error() != null ? response.last_error().code() : null;
            String failureReason = response.last_error() != null ? response.last_error().reason() : null;

            return new KycSyncProviderResponse(
                kycStatus,
                firstName,
                lastName,
                dob,
                country,
                failureCode,
                failureReason
        );



        } catch (HttpClientErrorException.NotFound ex) {
            throw new KycException(KycErrorCode.SESSION_NOT_FOUND, "Stripe session not found: " + providerSessionId, ex);

        } catch (HttpClientErrorException ex) {
            log.warn("Stripe rejected KYC sync for sessionId={}: {}", providerSessionId, ex.getResponseBodyAsString());
            throw new KycException(KycErrorCode.STRIPE_API_ERROR, "Stripe rejected KYC sync: " + ex.getStatusCode(), ex);

        } catch (RestClientException ex) {
            log.error("Failed to reach Stripe Identity during sync for sessionId={}", providerSessionId, ex);
            throw new KycException(KycErrorCode.PROVIDER_UNAVAILABLE, "Unable to reach Stripe Identity", ex);
        }
        
        
    }

    public KycSyncProviderResponse fallbackFetchKyc(String providerSessionId, Throwable ex) {
        if (ex instanceof KycException kycEx) {
            throw kycEx;
        }
        log.error("CircuitBreaker/Fallback triggered for sessionId={}: {}", providerSessionId, ex.getMessage());
        throw new KycException(KycErrorCode.PROVIDER_UNAVAILABLE, "Stripe kyc service is temporarily unavailable", ex);
    }

    private KycStatus fetchStatus(StripeVerificationSessionResponse response) {
        String stripeStatus = response.status();

        if ("verified".equals(stripeStatus)) {
            return KycStatus.KYC_VERIFIED;
        }

        if ("requires_input".equals(stripeStatus)) {
            return KycStatus.KYC_REQUIRES_INPUT;
        }

        if ("processing".equals(stripeStatus)) {
            return KycStatus.KYC_PROCESSING;
        }

        if ("canceled".equals(stripeStatus)) {
            return KycStatus.KYC_CANCELED;
        }

        return KycStatus.KYC_PENDING;
    }

}
