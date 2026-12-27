package com.vis.bankvalidation.provider;

import com.vis.bankvalidation.dto.request.BankVerificationRequest;
import com.vis.bankvalidation.dto.response.BankVerificationProviderResponse;

public interface BankVerificationProvider {

    String getProviderName();
    
    BankVerificationProviderResponse createSetupIntent(BankVerificationRequest request);

}