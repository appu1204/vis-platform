package com.vis.userverification.provider;

import com.vis.userverification.dto.request.KycSessionRequest;
import com.vis.userverification.dto.response.KycSessionProviderResponse;
import com.vis.userverification.dto.response.KycSyncProviderResponse;

public interface KycSessionProvider {

    String getProviderName();

    KycSessionProviderResponse createVerificationSession(KycSessionRequest request, String idempotencyKey);

    KycSyncProviderResponse fetchVerificationSession(String providerSessionId);
}
