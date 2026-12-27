package com.vis.bankvalidation.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum BankErrorCode {

    /**
     * 400 - Input - Validation
     */
    INVALID_REQUEST("BANK_400_VALIDATION", HttpStatus.BAD_REQUEST, "Invalid bank input payload"),

    INVALID_MICRODEPOSIT_INPUT("BANK_400_MICRODEPOSIT", HttpStatus.BAD_REQUEST, "Provide either 2 microdeposit amounts or descriptor code"),

    INVALID_ROUTING_NUMBER("BANK_400_INVALID_ROUTING", HttpStatus.BAD_REQUEST, "Routing number failed ABA checksum validation"),

    CUSTOMER_MISMATCH("BANK_400_WRONG_CUSTOMER", HttpStatus.BAD_REQUEST, "Customer does not match the stripeCustomerId"),

    /**
     * 404 / 409 - State & Resource Errors
     */
    BANK_VERIFICATION_NOT_FOUND("BANK_404_NOT_FOUND", HttpStatus.NOT_FOUND, "Bank verification record not found"),

    INVALID_VERIFICATION_STATE("BANK_409_INVALID_STATE", HttpStatus.CONFLICT, "Operation not allowed in current bank verification state"),

    DUPLICATE_BANK_VERIFICATION("BANK_409_DUPLICATE", HttpStatus.CONFLICT, "Bank verification already exists for this case"),

    KYC_NOT_VERIFIED("KYC_409_NOT_VERIFIED", HttpStatus.CONFLICT, "Kyc is not verified"),

    MAX_ATTEMPTS_EXCEEDED("BANK_429_REQUEST_EXCEED", HttpStatus.TOO_MANY_REQUESTS, "Maximum bank verification attempts exceeded"),


    /**
     * 500 - Provider & Resilience4j Errors
     */
    
    KYC_SERVICE_UNAVAILABLE("KYC_503_UNAVAILABLE", HttpStatus.SERVICE_UNAVAILABLE, "KYC service is not running or unreachable"),
    
    PROVIDER_UNAVAILABLE("BANK_503_PROVIDER_UNAVAILABLE", HttpStatus.SERVICE_UNAVAILABLE, "Bank verification provider is currently unavailable"),

    PROVIDER_TIMEOUT("BANK_504_PROVIDER_TIMEOUT", HttpStatus.GATEWAY_TIMEOUT, "Bank verification provider request timed out"),

    INTERNAL_SERVER_ERROR("BANK_500_INTERNAL", HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected internal error");

    private final String code;
    private final HttpStatus status;
    private final String defaultMessage;
}