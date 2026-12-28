package com.vis.bankvalidation.service.impl;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.vis.bankvalidation.config.KycClient;
import com.vis.bankvalidation.dto.request.BankVerificationRequest;
import com.vis.bankvalidation.dto.request.MicrodepositVerifyRequest;
import com.vis.bankvalidation.dto.response.BankVerificationProviderResponse;
import com.vis.bankvalidation.dto.response.BankVerificationResponse;
import com.vis.bankvalidation.dto.response.KycCaseIdSummaryResponse;
import com.vis.bankvalidation.entity.BankVerification;
import com.vis.bankvalidation.enums.BankErrorCode;
import com.vis.bankvalidation.enums.BankVerificationStatus;
import com.vis.bankvalidation.exception.BankVerificationException;
import com.vis.bankvalidation.mapper.BankVerificationMapper;
import com.vis.bankvalidation.provider.BankVerificationProvider;
import com.vis.bankvalidation.repository.BankVerificationRepository;
import com.vis.bankvalidation.service.BankVerificationService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor    
public class BankVerificationServiceImpl implements BankVerificationService{
    
    private final BankVerificationRepository bankVerificationRepository;
    private final BankVerificationMapper bankVerificationMapper;
    private final KycClient kycClient;
    private final BankVerificationProvider bankVerificationProvider;

    @Override
    @Transactional
    public BankVerificationResponse initiateBankVerification(BankVerificationRequest request) {

        /** 
         * check 1
         * routing number is valid or not (stripe system (US bank code))
         */
        if(!isValidAbaRouting(request.routingNumber())) {
            throw new BankVerificationException(BankErrorCode.INVALID_ROUTING_NUMBER, "Routing number failed ABA checksum validation");
        }

        /**
         * Check 2 -> Idempotency and Attempt Limit check 
         * suppose bank verification is pending or verified and the client request so not to create another 
         * request on the provider side (Stripe -> POST setup_intent)
         */
        Optional<BankVerification> existingOpt = bankVerificationRepository.findByCaseId(request.caseId());

        if (existingOpt.isPresent()) {
            BankVerification existing = existingOpt.get();

            if (existing.getStatus() == BankVerificationStatus.BANK_VERIFIED
                    || existing.getStatus() == BankVerificationStatus.BANK_PENDING) {
                return bankVerificationMapper.toResponse(existing);
            }

            if (existing.getAttemptCount() >= 3) {
                throw new BankVerificationException(BankErrorCode.MAX_ATTEMPTS_EXCEEDED, "Maximum bank verification attempts exceeded for caseId=" + request.caseId());
            }
        }

        /**
         * check 3
         * To Fetch th e kycVerifiedName from the kyc service 
         */
        String kycVerifiedName = fetchAndValidateKycName(request);

        /**
         * check 4
         * check that user name that is coming in request match with the kycVerified Name
         * but the provider is in test mode so it will not work for the differents name 
         */
        BankVerificationProviderResponse providerResp = bankVerificationProvider.createSetupIntent(request);

        BankVerification entity = existingOpt.orElseGet(BankVerification::new);
        entity.setCaseId(request.caseId());
        entity.setExternalUserId(request.externalUserId());
        entity.setStripeCustomerId(request.stripeCustomerId());
        entity.setProvider(bankVerificationProvider.getProviderName());
        entity.setProviderIntentId(providerResp.providerIntentId());
        entity.setProviderPaymentMethodId(providerResp.paymentMethodId());
        entity.setRoutingNumber(request.routingNumber());
        entity.setAccountNumber(request.accountNumber());
        entity.setAccountHolderName(request.accountHolderName().trim());
        entity.setAccountHolderType(request.accountHolderType());
        entity.setKycVerifiedName(kycVerifiedName);
        entity.setNameMatchPassed(kycVerifiedName.equalsIgnoreCase(request.accountHolderName().trim()));
        entity.setAttemptCount(entity.getAttemptCount() + 1);
        entity.setStatus(BankVerificationStatus.BANK_PENDING);

        return bankVerificationMapper.toResponse(bankVerificationRepository.save(entity));

    }

    /*--------------------- Helper methods for initiate Bank Verifications ------------------- */

    private boolean isValidAbaRouting(String routingNumber) {
        if (routingNumber == null || !routingNumber.matches("\\d{9}")) {
            return false;
        }
        int[] digits = new int[routingNumber.length()];
        for (int i = 0; i < routingNumber.length(); i++) {
            digits[i] = routingNumber.charAt(i)-'0';
        }
        int checksum = 3 * (digits[0] + digits[3] + digits[6])
            + 7 * (digits[1] + digits[4] + digits[7])
            + (digits[2] + digits[5] + digits[8]);

        return checksum % 10 == 0;
    }

    /** ---> fetch and validate kyc name <----*/

    private String fetchAndValidateKycName(BankVerificationRequest request) {
        KycCaseIdSummaryResponse kyc = kycClient.getKycSummary(request.caseId());

        if(kyc == null) {
            throw new BankVerificationException(BankErrorCode.BANK_VERIFICATION_NOT_FOUND, "No KYC session found for caseId=" + request.caseId());
        }
        if (!"KYC_VERIFIED".equalsIgnoreCase(kyc.status())) {
            throw new BankVerificationException(BankErrorCode.KYC_NOT_VERIFIED, "Cannot validate bank before KYC is verified. Current status=" + kyc.status());
        }
        if (!request.stripeCustomerId().equals(kyc.stripeCustomerId())) {
            throw new BankVerificationException(BankErrorCode.CUSTOMER_MISMATCH,"customer does not match the stripeCustomerId");
        }
        String verifiedName = kyc.verifiedFirstName() + " " + kyc.verifiedLastName();
        return verifiedName;
    }

    /**
     * 2 method for verifyMicrodeposits 
     */

    @Override
    public BankVerificationResponse verifyMicrodeposits(MicrodepositVerifyRequest request) {
        boolean hasAmounts = request.amounts() != null && request.amounts().size() == 2
                && request.amounts().stream().allMatch(a -> a != null && a > 0);
        boolean hasCode = request.descriptorCode() != null && !request.descriptorCode().isBlank();

        if (hasAmounts == hasCode) {
            throw new BankVerificationException(BankErrorCode.INVALID_MICRODEPOSIT_INPUT);
        }

        BankVerification entity = bankVerificationRepository.findByCaseId(request.caseId())
                .orElseThrow(() -> new BankVerificationException(
                        BankErrorCode.BANK_VERIFICATION_NOT_FOUND,
                        "No bank verification found for caseId=" + request.caseId()));

        if (entity.getStatus() == BankVerificationStatus.BANK_VERIFIED) {
            return bankVerificationMapper.toResponse(entity);
        }
        if (entity.getStatus() != BankVerificationStatus.BANK_PENDING) {
            throw new BankVerificationException(BankErrorCode.INVALID_VERIFICATION_STATE);
        }

        BankVerificationProviderResponse resp = bankVerificationProvider.verifyMicrodeposits(
                entity.getProviderIntentId(), request.amounts(), request.descriptorCode());

        if ("succeeded".equalsIgnoreCase(resp.status())) {
            entity.setStatus(BankVerificationStatus.BANK_VERIFIED);
            entity.setVerifiedAt(Instant.now());
            entity.setFailureCode(null);
            entity.setFailureReason(null);
            if (resp.paymentMethodId() != null) {
                entity.setProviderPaymentMethodId(resp.paymentMethodId());
            }
        }

        return bankVerificationMapper.toResponse(bankVerificationRepository.save(entity));
    }

}
