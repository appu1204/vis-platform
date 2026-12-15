package com.vis.uservalidation.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vis.uservalidation.entity.BlockedUser;

public interface BlockedUserRepository extends JpaRepository<BlockedUser, Long>{
    

}
