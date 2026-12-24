package com.vis.userverification.dto.response;

public record KycCaseIdResponse(
    String caseId,
    String stripeCustomerId,
    String status,
    String verifiedFirstName,
    String verifiedLastName
) {}

