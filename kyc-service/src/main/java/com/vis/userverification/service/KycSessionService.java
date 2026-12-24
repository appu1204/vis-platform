package com.vis.userverification.service;

import com.vis.userverification.dto.request.KycSessionRequest;
import com.vis.userverification.dto.response.KycCaseIdResponse;
import com.vis.userverification.dto.response.KycSessionResponse;
import com.vis.userverification.dto.response.KycVerificationStatusResponse;

public interface KycSessionService {

    KycSessionResponse createOrGetSession(KycSessionRequest request);

    KycVerificationStatusResponse syncSession(String providerSessionId);

    KycCaseIdResponse kycSummary(String caseId);
}
