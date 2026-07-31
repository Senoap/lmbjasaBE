package com.lmb.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_barang")
@Data
public class Barang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String namaBarang;

    @Column(length = 50)
    private String kategori = "Umum";

    @Column(name = "stok_internal")
    private Integer stokInternal = 0;

    @Column(name = "harga_sewa_per_hari", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaSewaPerHari;

    @Column(columnDefinition = "TEXT")
    private String deskripsi;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}