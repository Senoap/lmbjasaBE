package com.lmb.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_pengeluaran")
@Data
public class Pengeluaran {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "vendor_id")
    private Vendor vendor; // Opsional jika pembayaran modal ke vendor luar

    @Column(name = "tanggal_pengeluaran")
    private LocalDateTime tanggalPengeluaran = LocalDateTime.now();

    @Column(length = 100)
    private String kategori; // SEWA_VENDOR, OPERASIONAL, dll.

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal jumlah;

    @Column(columnDefinition = "TEXT")
    private String keterangan;
}