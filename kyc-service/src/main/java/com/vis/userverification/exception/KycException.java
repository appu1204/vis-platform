package com.vis.userverification.exception;

import com.vis.userverification.enums.KycErrorCode;

import lombok.Getter;

@Getter

public class KycException extends RuntimeException{

    private final KycErrorCode errorCode;

    public KycException(KycErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
    }

    public KycException(KycErrorCode errorCode, String customMessage) {
        super(customMessage);
        this.errorCode = errorCode;
    }

    public KycException(KycErrorCode errorCode, String customMessage, Throwable cause) {
        super(customMessage, cause);
        this.errorCode = errorCode;
    }

}
