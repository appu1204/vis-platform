package com.vis.bankvalidation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.vis.bankvalidation.dto.response.KycCaseIdSummaryResponse;
import com.vis.bankvalidation.enums.BankErrorCode;
import com.vis.bankvalidation.exception.BankVerificationException;

@Component
public class KycClient {

    private final RestClient restClient;
    private final String kycBaseUrl;

    public KycClient(RestClient.Builder restClientBuilder,
                     @Value("${vis.kyc.base-url:http://localhost:8082}") String kycBaseUrl) {
        this.kycBaseUrl = kycBaseUrl;
        this.restClient = restClientBuilder
                .baseUrl(kycBaseUrl)
                .build();
    }

    public KycCaseIdSummaryResponse getKycSummary(String caseId) {
        try {
            return restClient.get()
                    .uri("/v1/identity/verifications/cases/{caseId}", caseId)
                    .retrieve()
                    .body(KycCaseIdSummaryResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new BankVerificationException(BankErrorCode.BANK_VERIFICATION_NOT_FOUND, "No KYC session found in kyc-service for caseId=" + caseId);
        
        } catch (ResourceAccessException ex) {
            throw new BankVerificationException(BankErrorCode.KYC_SERVICE_UNAVAILABLE, "kyc-service is not running or unreachable at " + kycBaseUrl, ex);

        } catch (HttpServerErrorException ex) {
            throw new BankVerificationException(BankErrorCode.KYC_SERVICE_UNAVAILABLE, "kyc-service returned server error: " + ex.getStatusCode(), ex);
        }
    }
}