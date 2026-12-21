package com.vis.uservalidation.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vis.uservalidation.entity.ValidatedUser;

public interface ValidatedUserRepository extends JpaRepository<ValidatedUser, String> {

    Optional<ValidatedUser> findByExternalUserId(String externalUserId);

    boolean existsByEmailOrPhone(String email, String phone);
}