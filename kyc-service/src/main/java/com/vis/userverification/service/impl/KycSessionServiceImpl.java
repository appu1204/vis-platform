package com.vis.userverification.service.impl;

import com.vis.userverification.exception.KycException;
import com.vis.userverification.mapper.KycSessionMapper;
import com.vis.userverification.provider.KycSessionProvider;
import com.vis.userverification.repository.KycSessionRepository;
import com.vis.userverification.repository.KycStatusHistoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vis.userverification.dto.request.KycSessionRequest;
import com.vis.userverification.dto.response.KycSessionProviderResponse;
import com.vis.userverification.dto.response.KycSessionResponse;
import com.vis.userverification.entity.KycSession;
import com.vis.userverification.enums.KycErrorCode;
import com.vis.userverification.enums.KycStatus;
import com.vis.userverification.service.KycSessionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KycSessionServiceImpl implements KycSessionService{

    private final KycSessionProvider kycSessionProvider;
    private final KycSessionRepository kycSessionRepository;
    private final KycSessionMapper kycSessionMapper;
    private final KycStatusHistoryRepository kycStatusHistoryRepository;

    @Override
    @Transactional
    public KycSessionResponse createOrGetSession(KycSessionRequest request) {

        /**
         * 1st -> Wrong Environment / Fake CustomerId
         * check the the customer is coming from the right provider
         * suppose Stripe -> cus_...
         * Demo -> Demo_... 
         * here validate provider compatibility
         * Check customer ID matches active provider 
         */
        validateProviderCompatibility(request);

        /**
         * 2nd -> CaseId Miss-use / Wrong user trying to enter with caseId
         * suppose from the external side something went wrong and request came with caseId and that
         * caseId was of different externalUser
         * so in this scenario any attacker try to get verify with verified user caseId so 
         * need to be check in the db that caseId exsist with same externalUserId
         */
        KycSession exsiting = kycSessionRepository.findByCaseId(request.caseId()).orElse(null);
        if (exsiting != null) {
            validateExistingSession(exsiting, request);

            if (exsiting.getStatus()== KycStatus.KYC_VERIFIED || exsiting.getStatus() == KycStatus.KYC_PENDING) {
                return kycSessionMapper.toResponse(exsiting);
            }
        }

        /**
         * 3rd -> Attempt calculation
         * 
         */
        KycStatus prevStatus = (exsiting != null)? exsiting.getStatus():null;
        int attempt = (exsiting == null) ? 1 : exsiting.getAttemptCount()+1;
        String idempotencyKey = request.caseId() + "-attempt-" + attempt;

        /**
         * call to provider for creation verification_session
         */
        KycSessionProviderResponse result = kycSessionProvider.createVerificationSession(request, idempotencyKey);

        /**
         * 
         */
        KycSession session = (exsiting != null) ? exsiting : new KycSession();
        kycSessionMapper.updateEntity(session, request, result, kycSessionProvider.getProviderName(), attempt);
        session.setFailureCode(null);
        session.setFailureReason(null);

        KycSession saved = kycSessionRepository.save(session);
        kycStatusHistoryRepository.save(
            kycSessionMapper.toHistory(
                saved, 
                prevStatus, 
                "Attempt " + attempt + " session created via " + saved.getProvider())
            );
        return kycSessionMapper.toResponse(saved);
        
    }


    /* helper functions*/
    private void validateProviderCompatibility(KycSessionRequest request) {
        if ("STRIPE".equals(kycSessionProvider.getProviderName()) 
                && (request.stripeCustomerId().startsWith("cus_demo_"))) {
            throw new KycException(KycErrorCode.VALIDATION_ERROR, "Cannot use deffirent customer ID with STRIPE provider");
        }
    }

    private void validateExistingSession(KycSession exsiting, KycSessionRequest request) {
        if (!exsiting.getExternalUserId().equals(request.externalUserId()) 
                || !exsiting.getStripeCustomerId().equals(request.stripeCustomerId())) {
            throw new KycException(KycErrorCode.VALIDATION_ERROR, "caseId already belongs to a different user or customer");
        }

        if (exsiting.getStatus() == KycStatus.KYC_VERIFIED || exsiting.getStatus() == KycStatus.KYC_PENDING) {
            return;
        }

        if(exsiting.getStatus() == KycStatus.KYC_FAILED) {
            throw new KycException(KycErrorCode.MAX_ATTEMPTS_EXCEEDED,"KYC session permanently failed/canceled; start a new caseId");
        }

        if(exsiting.getAttemptCount() >= 5) {
            throw new KycException(KycErrorCode.MAX_ATTEMPTS_EXCEEDED);
        }
    }

}
