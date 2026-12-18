package com.vis.userverification.dto.response;

import java.util.UUID;

import com.vis.userverification.enums.KycStatus;

public record KycSessionResponse(
    UUID kycSessionId,
    String caseId,
    String externalUserId,
    String stripeCustomerId,
    String email,
    String provider,
    String providerSessionId,
    String kycUrl,
    KycStatus status,
    int attemptCount,
    String failureCode,
    String failureReason
) {}
