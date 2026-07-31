package com.lmb.backend.repository;

import com.lmb.backend.entity.User;
import com.lmb.backend.enums.RoleUser; // Sesuaikan dengan package enum role kamu
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    @Query("SELECT u FROM User u WHERE u.role.id = :roleId")
    List<User> findByRoleId(@Param("roleId") Long roleId);

    // Mencari user berdasarkan banyak role_id (untuk Owner & Oprational)
    @Query("SELECT u FROM User u WHERE u.role.id IN :roleIds")
    List<User> findByRoleIds(@Param("roleIds") List<Long> roleIds);
}