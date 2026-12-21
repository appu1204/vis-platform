package com.vis.userverification.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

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
@Table(name = "kyc_status_history")
@Getter
@Setter
@NoArgsConstructor
public class KycStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "case_id", nullable = false, length = 64)
    private String caseId;

    @Column(name = "provider_session_id", nullable = false, length = 128)
    private String providerSessionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 32)
    private KycStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 32)
    private KycStatus toStatus;

    @Column(name = "event_note", length = 512)
    private String eventNote;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
}