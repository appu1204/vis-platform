package com.vis.bankvalidation.dto.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;

public record MicrodepositVerifyRequest(
    @NotBlank(message = "caseId is required")
    String caseId,
    List<Integer> amounts,
    String descriptorCode
) {}
