package com.vis.bankvalidation.dto.response;

import java.time.Instant;

import com.vis.bankvalidation.enums.BankVerificationStatus;

public record BankVerificationResponse(
    String bankVerificationId,
    String caseId,
    String externalUserId,
    String providerIntentId,
    String paymentMethod,
    String routingLast4,
    String accountLast4,
    BankVerificationStatus status,
    String failureReason,
    String failureCode,
    Instant verifiedAt
) {}
