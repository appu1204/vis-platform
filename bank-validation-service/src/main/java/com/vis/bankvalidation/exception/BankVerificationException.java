package com.vis.bankvalidation.exception;

import com.vis.bankvalidation.enums.BankErrorCode;

import lombok.Getter;

@Getter
public class BankVerificationException extends RuntimeException{
    private final BankErrorCode errorCode;

    public BankVerificationException(BankErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
    }

    public BankVerificationException(BankErrorCode errorCode, String customMessage) {
        super(customMessage);
        this.errorCode = errorCode;
    }

    public BankVerificationException(BankErrorCode errorCode, String customMessage, Throwable cause) {
        super(customMessage, cause);
        this.errorCode = errorCode;
    }
}
