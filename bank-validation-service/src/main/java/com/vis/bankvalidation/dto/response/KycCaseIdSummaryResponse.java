package com.vis.bankvalidation.dto.response;

public record KycCaseIdSummaryResponse(
    String caseId,
    String stripeCustomerId,
    String status,
    String verifiedFirstName,
    String verifiedLastName
) {}
