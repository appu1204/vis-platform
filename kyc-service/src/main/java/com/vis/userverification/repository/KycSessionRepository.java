package com.vis.userverification.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vis.userverification.entity.KycSession;

public interface KycSessionRepository extends JpaRepository<KycSession, UUID>{
    Optional<KycSession> findByCaseId(String caseId);
    Optional<KycSession> findByProviderSessionId(String providerSessionId);
}
