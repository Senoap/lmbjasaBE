package com.lmb.backend.entity;

import com.lmb.backend.enums.RoleUser;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tbl_administrator")
@Data
public class SuperAdministrator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    private String namaLengkap;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleUser roleUser;


}