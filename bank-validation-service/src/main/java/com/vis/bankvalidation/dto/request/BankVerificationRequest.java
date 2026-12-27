package com.vis.bankvalidation.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BankVerificationRequest(

    @NotBlank(message = "caseId is required")
    @Size(max = 64)
    String caseId,

    @NotBlank(message = "externalUserId is required")
    @Size(max = 64)
    String externalUserId,

    @NotBlank(message = "stripeCustomerId is required")
    @Pattern(regexp = "^cus_[A-Za-z0-9]+$", message = "Invalid stripeCustomerId format")
    String stripeCustomerId,

    @NotBlank(message = "email is required")
    @Email(message = "Invalid email format")
    String email,

    @NotBlank(message = "routingNumber is required")
    @Pattern(regexp = "^\\d{9}$", message = "routingNumber must be 9 digits")
    String routingNumber,

    @NotBlank(message = "accountNumber is required")
    @Pattern(regexp = "^\\d{4,17}$", message = "accountNumber must be 4 to 17 digits")
    String accountNumber,

    @NotBlank(message = "accountHolderName is required")
    @Size(max = 256)
    String accountHolderName,

    @NotBlank(message = "accountHolderType is required")
    @Pattern(regexp = "^(individual|company)$", message = "accountHolderType must be 'individual' or 'company'")
    String accountHolderType,

    String clientIp,
    String userAgent
) {}