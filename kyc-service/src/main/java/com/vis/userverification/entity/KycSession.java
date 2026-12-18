package com.vis.userverification.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.vis.userverification.enums.KycStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "kyc_sessions")
@Getter
@Setter
@NoArgsConstructor

public class KycSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "case_id", nullable = false, unique = true, length = 64)
    private String caseId;

    @Column(name = "external_user_id", nullable = false, length = 64)
    private String externalUserId;

    @Column(name = "stripe_customer_id", nullable = false, length = 64)
    private String stripeCustomerId;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "provider", nullable = false, length = 20)
    private String provider; 

    @Column(name = "provider_session_id", nullable = false, unique = true, length = 128)
    private String providerSessionId;

    @Column(name = "verification_type", nullable = false, length = 20)
    private String verificationType; 

    @Column(name = "kyc_url", nullable = false, length = 1024)
    private String kycUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private KycStatus status;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "verified_first_name", length = 128)
    private String verifiedFirstName;

    @Column(name = "verified_last_name", length = 128)
    private String verifiedLastName;

    @Column(name = "verified_dob", length = 20)
    private String verifiedDob;

    @Column(name = "verified_country", length = 10)
    private String verifiedCountry;

    @Column(name = "failure_code", length = 64)
    private String failureCode;

    @Column(name = "failure_reason", length = 512)
    private String failureReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}