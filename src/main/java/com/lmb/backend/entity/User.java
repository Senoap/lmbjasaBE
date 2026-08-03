package com.lmb.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_user")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String namaLengkap;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;  // Disimpan dalam bentuk hash BCrypt

    @Column(nullable = false)
    private String kontak;

    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "special_delete_access")
    private Boolean specialDeleteAccess = false;

    // Di dalam class User.java
    @Column(name = "is_first_login")
    private Boolean isFirstLogin = true; // Default true untuk user baru
}