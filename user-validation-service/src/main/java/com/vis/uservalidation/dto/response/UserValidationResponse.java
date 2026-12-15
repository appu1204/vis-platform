package com.vis.uservalidation.dto.response;

import java.time.Instant;

import com.vis.uservalidation.enums.ValidationStatus;

public record UserValidationResponse(
    String userId,
    String externalUserId,
    String stripeCustomerId,
    String provider,
    ValidationStatus validationStatus,
    String rejectionReason,
    Instant validatedAt
) {}
