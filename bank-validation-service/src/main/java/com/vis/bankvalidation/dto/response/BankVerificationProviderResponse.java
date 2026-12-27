package com.vis.bankvalidation.dto.response;

public record BankVerificationProviderResponse(
    String providerIntentId,
    String paymentMethodId,
    String status
) {}
