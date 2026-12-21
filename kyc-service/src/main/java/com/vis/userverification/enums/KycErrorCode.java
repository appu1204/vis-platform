package com.vis.userverification.enums;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
@Getter
@RequiredArgsConstructor

public enum KycErrorCode {

    VALIDATION_ERROR("KYC_400_VALIDATION", HttpStatus.BAD_REQUEST, "Invalid KYC request payload"),

    SESSION_NOT_FOUND("KYC_404_NOT_FOUND", HttpStatus.NOT_FOUND, "KYC Session not found"),

    MAX_ATTEMPTS_EXCEEDED("KYC_422_MAX_ATTEMPTS", HttpStatus.UNPROCESSABLE_ENTITY, "Maximum KYC retry attempts exceeded"),

    STRIPE_API_ERROR("KYC_502_PROVIDER_ERROR", HttpStatus.BAD_GATEWAY, "External KYC provider rejected the request"),

    PROVIDER_UNAVAILABLE("KYC_503_PROVIDER_UNAVAILABLE", HttpStatus.SERVICE_UNAVAILABLE, "KYC provider is temporarily unavailable"),

    INTERNAL_ERROR("KYC_500_INTERNAL", HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected internal error");

    private final String code;
    private final HttpStatus status;
    private final String defaultMessage;

}
