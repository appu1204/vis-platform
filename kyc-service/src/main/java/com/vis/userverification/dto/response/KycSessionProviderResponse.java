package com.vis.userverification.dto.response;

import com.vis.userverification.enums.KycStatus;

public record KycSessionProviderResponse(
    String providerSessionId,
    String kycUrl,
    KycStatus status
) {}
