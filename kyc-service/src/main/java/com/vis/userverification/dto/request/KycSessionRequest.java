package com.vis.userverification.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record KycSessionRequest(
    @NotBlank(message = "caseId is required")
    String caseId,

    @NotBlank(message = "externalUserId is required")
    String externalUserId,

    @NotBlank(message = "stripeCustomerId is required")
    @Pattern(regexp = "^cus_[a-zA-Z0-9_]+$", message = "stripeCustomerId must start with 'cus_'")
    String stripeCustomerId,

    @NotBlank(message = "email is required")
    @Email(message = "email must be valid")
    String email,

    @NotBlank(message = "verificationType is required")
    @Pattern(regexp = "^(document|id_number)$", message = "verificationType must be 'document' or 'id_number'")
    String verificationType,

    Boolean requireLiveCapture,
    Boolean requireMatchingSelfie,

    String returnUrl
) {}
