package com.lmb.backend.repository;

import com.lmb.backend.entity.SuperAdministrator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SuperAdminRepository extends JpaRepository<SuperAdministrator, Long> {
    Optional<SuperAdministrator> findByUsername(String username);
}