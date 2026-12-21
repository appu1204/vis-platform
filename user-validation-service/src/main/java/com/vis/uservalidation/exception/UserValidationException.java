package com.vis.uservalidation.exception;

import com.vis.uservalidation.enums.ErrorCode;

import lombok.Getter;

@Getter
public class UserValidationException extends RuntimeException{

    private final ErrorCode errorCode;

    public UserValidationException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
    }

    public UserValidationException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public UserValidationException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}
