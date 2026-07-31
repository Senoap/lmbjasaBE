package com.lmb.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tbl_role")
@Data
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String namaRole; // super_admin, owner, admin, oprasional

    @Column(columnDefinition = "TEXT")
    private String deskripsi;
}