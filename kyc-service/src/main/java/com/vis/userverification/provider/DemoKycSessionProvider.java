package com.vis.userverification.provider;

import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import com.vis.userverification.dto.request.KycSessionRequest;
import com.vis.userverification.dto.response.KycSessionProviderResponse;
import com.vis.userverification.dto.response.KycSyncProviderResponse;
import com.vis.userverification.enums.KycErrorCode;
import com.vis.userverification.enums.KycStatus;

@Component
@ConditionalOnProperty(name = "vis.kyc.provider", havingValue = "demo")
@RefreshScope
public class DemoKycSessionProvider implements KycSessionProvider{

    @Override
    public String getProviderName() {
        return "DEMO";
    }

    @Override
    public KycSessionProviderResponse createVerificationSession(KycSessionRequest request, String idempotencyKey) {
        String demoSessionId = "vs_demo_" + UUID.randomUUID().toString().substring(0,10);
        String demoKycUrl = "https://demo-kyc/local/verify" + demoSessionId;
        
        return new KycSessionProviderResponse(
            demoSessionId,
            demoKycUrl,
            KycStatus.KYC_PENDING
        );
    }

    @Override
    public KycSyncProviderResponse fetchVerificationSession(String providerSessionId) {

        KycStatus kycStatus = KycStatus.KYC_VERIFIED;
        String firstName = "Demo";
        String lastName = "sample";
        String dob = "2000-01-01";
        String country = "US";
        String failureCode = null;
        String failureReason = null;

        return new KycSyncProviderResponse(
            kycStatus,
            firstName,
            lastName,
            dob,
            country,
            failureCode,
            failureReason
        );
    }
}
