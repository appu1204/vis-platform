package com.vis.userverification.provider;

import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.vis.userverification.dto.request.KycSessionRequest;
import com.vis.userverification.dto.response.KycSessionProviderResponse;
import com.vis.userverification.enums.KycStatus;

@Component
@ConditionalOnProperty(name = "vis.kyc.provider", havingValue = "demo")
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
}
