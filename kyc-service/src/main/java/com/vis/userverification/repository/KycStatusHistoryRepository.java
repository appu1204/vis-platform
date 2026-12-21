package com.vis.userverification.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vis.userverification.entity.KycStatusHistory;

public interface KycStatusHistoryRepository extends JpaRepository<KycStatusHistory, Long>{
    List<KycStatusHistory>findByCaseIdOrderByCreatedAtAsc(String caseId);
}
