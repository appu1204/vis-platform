package com.vis.userverification.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.vis.userverification.enums.KycStatus;

public record KycVerificationStatusResponse(
    UUID kycSessionId,
    String caseId,
    String externalUserId,
    String stripeCustomerId,
    String providerSessionId,
    KycStatus status,
    String verifiedFirstName,
    String verifiedLastName,
    String verifiedDob,
    String verifiedCountry,
    String failureCode,
    String failureReason,
    Instant updatedAt
) {}
