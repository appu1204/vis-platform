package com.vis.bankvalidation.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vis.bankvalidation.entity.BankVerification;

public interface BankVerificationRepository extends JpaRepository<BankVerification, String>{
    Optional<BankVerification> findByCaseId(String caseId);
}
