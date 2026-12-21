package com.vis.userverification.dto.response;

import com.vis.userverification.enums.KycStatus;

public record KycSyncProviderResponse(
    KycStatus status,
    String verifiedFirstName,
    String verifiedLastName,
    String verifiedDob,
    String verifiedCountry,
    String failureCode,
    String failureReason
) {}
