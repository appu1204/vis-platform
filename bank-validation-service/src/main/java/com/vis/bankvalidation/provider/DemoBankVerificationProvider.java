package com.vis.bankvalidation.provider;

import java.util.List;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.vis.bankvalidation.dto.request.BankVerificationRequest;
import com.vis.bankvalidation.dto.response.BankVerificationProviderResponse;
import com.vis.bankvalidation.enums.BankErrorCode;
import com.vis.bankvalidation.exception.BankVerificationException;

@Component
@ConditionalOnProperty(name = "vis.bank.provider", havingValue = "demo")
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

    @Override
    public BankVerificationProviderResponse verifyMicrodeposits(String providerIntentId, List<Integer> amounts, String descriptorCode) {
        boolean validAmounts = amounts != null && amounts.equals(List.of(32, 45));
        boolean validCode = "SM1234".equalsIgnoreCase(descriptorCode);

        if (!validAmounts && !validCode) {
            throw new BankVerificationException(
                    BankErrorCode.INVALID_MICRODEPOSIT_INPUT, "Demo expects amounts [32, 45] or descriptorCode SM1234");
        }
        return new BankVerificationProviderResponse(providerIntentId, "pm_demo_verified", "succeeded");
    }
}
