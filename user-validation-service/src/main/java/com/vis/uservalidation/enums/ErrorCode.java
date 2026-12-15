package com.vis.uservalidation.enums;

import org.springframework.http.HttpStatus;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Request validation failed"),

    PROVIDER_ERROR(HttpStatus.BAD_GATEWAY, "External provider request failed"),

    PPROVIDER_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "External provider is currently unavailable"),

    USER_BLOCKLISTED(HttpStatus.FORBIDDEN, "User is blocklisted and cannot be onboarded"),

    UNDERAGE_APPLICANT(HttpStatus.UNPROCESSABLE_ENTITY, "User must be at least 18 years old"),

    INVALID_DOB(HttpStatus.UNPROCESSABLE_ENTITY, "User age is invalid it should be less that 120"),
    
    UNSUPPORTED_COUNTRY(HttpStatus.UNPROCESSABLE_ENTITY, "Country is not supported for verification"),
    
    DUPLICATE_USER(HttpStatus.CONFLICT, "A user with this email or phone already exists");

    private final HttpStatus httpStatus;
    private final String defaultMessage;
}