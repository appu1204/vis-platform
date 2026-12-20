package com.vis.userverification.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StripeVerificationSessionResponse(
    String id,
    String url,
    String status
) {}
