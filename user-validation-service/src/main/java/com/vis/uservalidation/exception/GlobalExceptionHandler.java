package com.vis.uservalidation.exception;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.vis.uservalidation.dto.response.ApiResponse;
import com.vis.uservalidation.enums.ErrorCode;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserValidationException.class)
    public ResponseEntity<ApiResponse> handelUserValidationException(UserValidationException ex, HttpServletRequest request) {
        ErrorCode code = ex.getErrorCode();
        return exceptionResponse(code.getHttpStatus(), code.name(), ex.getMessage(), request, null);
    }



    // -> Helper to return the exception in format 
    private ResponseEntity<ApiResponse> exceptionResponse(
                HttpStatus status,
                String errorCode,
                String message,
                HttpServletRequest request,
                Map<String, String> fieldErrors) {
            ApiResponse body = new ApiResponse(
                Instant.now(),
                status.value(),
                errorCode,
                message,
                request.getRequestURI(),
                fieldErrors
            );
        return ResponseEntity.status(status).body(body);
    }
}
