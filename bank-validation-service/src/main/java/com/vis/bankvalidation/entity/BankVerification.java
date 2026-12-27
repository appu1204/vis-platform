package com.vis.bankvalidation.entity;

import com.vis.bankvalidation.enums.BankVerificationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "bank_verifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    private String id;

    @Column(name = "case_id", nullable = false, unique = true, length = 64)
    private String caseId;

    @Column(name = "external_user_id", nullable = false, length = 64)
    private String externalUserId;

    @Column(name = "stripe_customer_id", nullable = false, length = 64)
    private String stripeCustomerId;

    @Column(nullable = false, length = 20)
    private String provider;

    @Column(name = "provider_intent_id", unique = true, length = 100)
    private String providerIntentId;

    @Column(name = "provider_payment_method_id", length = 100)
    private String providerPaymentMethodId;

    @Column(name = "routing_number", nullable = false, length = 9)
    private String routingNumber;

    @Column(name = "account_number", nullable = false, length = 20)
    private String accountNumber;

    @Column(name = "account_holder_name", nullable = false, length = 256)
    private String accountHolderName;

    @Column(name = "account_holder_type", nullable = false, length = 20)
    private String accountHolderType;

    @Column(name = "kyc_verified_name", length = 256)
    private String kycVerifiedName;

    @Column(name = "name_match_passed")
    private Boolean nameMatchPassed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BankVerificationStatus status;

    @Builder.Default
    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount = 0;

    @Column(name = "failure_code", length = 100)
    private String failureCode;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}