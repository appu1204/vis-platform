package com.vis.bankvalidation.provider;

import java.util.List;

import com.vis.bankvalidation.dto.request.BankVerificationRequest;
import com.vis.bankvalidation.dto.response.BankVerificationProviderResponse;

public interface BankVerificationProvider {

    String getProviderName();
    
    BankVerificationProviderResponse createSetupIntent(BankVerificationRequest request);

    BankVerificationProviderResponse verifyMicrodeposits(String providerIntentId, List<Integer> amounts, String descriptorCode);
}