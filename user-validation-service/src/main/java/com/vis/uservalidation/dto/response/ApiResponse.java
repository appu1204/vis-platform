package com.vis.uservalidation.dto.response;

import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse(
    Instant timestamp,
    int status,
    String errorCode,
    String message,
    String path,
    Map<String, String> fieldErrors
) {}
