package com.lmb.backend.entity;

import com.lmb.backend.enums.MetodePembayaran;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_transaksi")
@Data
public class Transaksi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @Column(name = "tanggal_transaksi")
    private LocalDateTime tanggalTransaksi = LocalDateTime.now();

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal jumlahBayar;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private MetodePembayaran metodePembayaran; // TRANSFER, CASH, QRIS
}