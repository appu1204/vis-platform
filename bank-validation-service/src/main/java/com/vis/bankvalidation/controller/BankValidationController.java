package com.vis.bankvalidation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vis.bankvalidation.dto.request.BankVerificationRequest;
import com.vis.bankvalidation.dto.request.MicrodepositVerifyRequest;
import com.vis.bankvalidation.dto.response.BankVerificationResponse;
import com.vis.bankvalidation.service.BankVerificationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("v1/bank_verifications")
@RequiredArgsConstructor
public class BankValidationController {

    private final BankVerificationService bankVerificationService;

    @PostMapping("/verify")
    public ResponseEntity<BankVerificationResponse> initiateBankVerification(@Valid @RequestBody BankVerificationRequest request) {
        BankVerificationResponse response = bankVerificationService.initiateBankVerification(request);
        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/verify-microdeposits")
    public ResponseEntity<BankVerificationResponse> verifyMicrodeposits(@Valid @RequestBody MicrodepositVerifyRequest request) {
        BankVerificationResponse response = bankVerificationService.verifyMicrodeposits(request);
        return ResponseEntity.ok().body(response);
    }
}
