package com.vis.userverification.exception;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.vis.userverification.dto.response.ApiErrorResponse;
import com.vis.userverification.enums.KycErrorCode;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(KycException.class)
    public ResponseEntity<ApiErrorResponse> handleKycException(KycException ex, HttpServletRequest request) {
        KycErrorCode errorCode = ex.getErrorCode();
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
