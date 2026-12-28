package com.vis.bankvalidation.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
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

    private static final String KYC_SERVICE_URL = "http://kyc-service";
    // private static final String KYC_SERVICE_URL = "http://10.120.0.102:8082";
    private final RestClient restClient;

    public KycClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl(KYC_SERVICE_URL)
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
            throw new BankVerificationException(BankErrorCode.KYC_SERVICE_UNAVAILABLE, "kyc-service is not running or unreachable at " + KYC_SERVICE_URL, ex);

        } catch (HttpServerErrorException ex) {
            throw new BankVerificationException(BankErrorCode.KYC_SERVICE_UNAVAILABLE, "kyc-service returned server error: " + ex.getStatusCode(), ex);
        }
    }
}