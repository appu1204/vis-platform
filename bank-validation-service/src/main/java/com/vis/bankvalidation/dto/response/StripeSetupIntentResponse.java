package com.vis.bankvalidation.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StripeSetupIntentResponse(
    String id,
    String status,
    @JsonProperty("payment_method") String paymentMethod
) {}
