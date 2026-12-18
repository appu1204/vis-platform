package com.vis.userverification.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vis.userverification.dto.request.KycSessionRequest;
import com.vis.userverification.dto.response.KycSessionResponse;
import com.vis.userverification.service.KycSessionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/identity/verifications")
@RequiredArgsConstructor
public class KycSessionController {

    private final KycSessionService kycSessionService;
    @PostMapping()
    public ResponseEntity<KycSessionResponse> createSession (@Valid @RequestBody KycSessionRequest request) {
        KycSessionResponse response = kycSessionService.createOrGetSession(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
