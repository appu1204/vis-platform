package com.vis.bankvalidation.exception;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.vis.bankvalidation.dto.response.ApiErrorResponse;
import com.vis.bankvalidation.enums.BankErrorCode;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BankVerificationException.class)
    public ResponseEntity<ApiErrorResponse> handleBankException(BankVerificationException ex, HttpServletRequest request) {
        BankErrorCode errorCode = ex.getErrorCode();
        ApiErrorResponse response = new ApiErrorResponse(
            Instant.now(),
            errorCode.getStatus().value(),
            errorCode.getCode(),
            ex.getMessage(),
            request.getRequestURI(),
            null
        );
        return ResponseEntity.status(errorCode.getStatus()).body(response);
    }
}
