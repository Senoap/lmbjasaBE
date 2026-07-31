package com.lmb.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_vendor")
@Data
public class Vendor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String namaVendor;

    @Column(length = 100)
    private String kategoriVendor;

    @Column(length = 50)
    private String kontak; // No WhatsApp Vendor

    @Column(columnDefinition = "TEXT")
    private String alamat;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}