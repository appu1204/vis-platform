package com.vis.bankvalidation.service;

import com.vis.bankvalidation.dto.request.BankVerificationRequest;
import com.vis.bankvalidation.dto.request.MicrodepositVerifyRequest;
import com.vis.bankvalidation.dto.response.BankVerificationResponse;

public interface BankVerificationService {

    BankVerificationResponse initiateBankVerification(BankVerificationRequest request);

    BankVerificationResponse verifyMicrodeposits(MicrodepositVerifyRequest request);
}
