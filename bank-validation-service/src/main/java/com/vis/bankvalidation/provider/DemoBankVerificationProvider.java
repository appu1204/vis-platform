package com.vis.bankvalidation.provider;

import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.vis.bankvalidation.dto.request.BankVerificationRequest;
import com.vis.bankvalidation.dto.response.BankVerificationProviderResponse;

@Component
@ConditionalOnProperty(name = "vis.provider.name", havingValue = "demo")
public class DemoBankVerificationProvider implements BankVerificationProvider{
    
    @Override
    public String getProviderName() {
        return "DEMO";
    }

    @Override
    public BankVerificationProviderResponse createSetupIntent(BankVerificationRequest request) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        return new BankVerificationProviderResponse(
                "seti_demo_" + id,
                "pm_demo_" + id,
                "requires_action"
        );
    }
}
