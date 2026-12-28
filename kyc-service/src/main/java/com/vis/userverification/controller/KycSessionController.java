package com.vis.userverification.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vis.userverification.dto.request.KycSessionRequest;
import com.vis.userverification.dto.response.KycCaseIdResponse;
import com.vis.userverification.dto.response.KycSessionResponse;
import com.vis.userverification.dto.response.KycVerificationStatusResponse;
import com.vis.userverification.service.KycSessionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/identity/verifications")
@RequiredArgsConstructor
public class KycSessionController {

    private final KycSessionService kycSessionService;

    /**m
     * create verification session -> return kycUrl 
     */
    @PostMapping()
    public ResponseEntity<KycSessionResponse> createSession (@Valid @RequestBody KycSessionRequest request) {
        KycSessionResponse response = kycSessionService.createOrGetSession(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * sync the latest update of kyc status 
     * once user click the kycUrl verification link then it sync the latest status and give for next process
     * as for now currently webhook-service is not there so it take the status from the stripe 
     * and kafka is also not there so that it create the event so that orchestration listen and process
     * this controller will be automatically trigered as of now it will done mannualy 
     * once all the setup will be done then it will trigered automatically with the service provider.
     */

    @GetMapping("/{providerSessionId}/sync")
    public ResponseEntity<KycVerificationStatusResponse> syncSession(@PathVariable String providerSessionId) {
        KycVerificationStatusResponse response = kycSessionService.syncSession(providerSessionId);
        return ResponseEntity.ok().body(response);
    }

    /**
     * 
     */

    @GetMapping("/cases/{caseId}")
    public ResponseEntity<KycCaseIdResponse> kycSummary(@PathVariable String caseId) {
        KycCaseIdResponse response = kycSessionService.kycSummary(caseId);
        return ResponseEntity.ok().body(response);
    }
}
