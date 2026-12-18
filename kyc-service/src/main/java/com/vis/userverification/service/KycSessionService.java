package com.vis.userverification.service;

import com.vis.userverification.dto.request.KycSessionRequest;
import com.vis.userverification.dto.response.KycSessionResponse;

public interface KycSessionService {

    KycSessionResponse createOrGetSession(KycSessionRequest request);
}
