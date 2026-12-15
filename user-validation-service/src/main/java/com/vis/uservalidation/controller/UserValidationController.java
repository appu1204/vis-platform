package com.vis.uservalidation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vis.uservalidation.dto.request.UserValidationRequest;
import com.vis.uservalidation.dto.response.UserValidationResponse;
import com.vis.uservalidation.service.UserValidationService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("v1/users")
@AllArgsConstructor
public class UserValidationController {

    private final UserValidationService userValidationService;

    @PostMapping
    public ResponseEntity<UserValidationResponse> validateUser(@Valid @RequestBody
        UserValidationRequest request) {
        
        UserValidationResponse response = userValidationService.validateAndCreateCustomer(request);
        return ResponseEntity.ok(response);
    }
    
}
