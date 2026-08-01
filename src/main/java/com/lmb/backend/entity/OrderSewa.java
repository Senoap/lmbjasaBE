package com.lmb.backend.entity;

import com.lmb.backend.enums.StatusOrder;
import com.lmb.backend.enums.TipePemesan;
import com.lmb.backend.enums.StatusInvoice;

import jakarta.persistence.*;

import lombok.Data;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "tbl_order_sewa")
@Data
public class OrderSewa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipePemesan tipePemesan; // 'PELANGGAN' atau 'VENDOR'

    @ManyToOne
    @JoinColumn(name = "pelanggan_id")
    private Pelanggan pelanggan;

    @ManyToOne
    @JoinColumn(name = "vendor_id")
    private Vendor vendor;

    @Column(length = 100)
    private String pic;

    @Column(name = "alamat_acara", columnDefinition = "TEXT")
    private String alamatAcara;

    @Column(name = "lama_sewa")
    private Integer lamaSewa;

    @Column(nullable = false)
    private LocalDate tanggalOrder;

    @Column(nullable = false)
    private LocalDate tanggalAcara;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private StatusOrder statusOrder = StatusOrder.BARU;

    @Column(columnDefinition = "TEXT")
    private String shareLocUrl;

    @ManyToOne
    @JoinColumn(name = "petugas_1_id")
    private User petugas1; // Petugas lapangan pertama

    @ManyToOne
    @JoinColumn(name = "petugas_2_id")
    private User petugas2; // Petugas lapangan kedua

    @ManyToOne
    @JoinColumn(name = "assigned_by")
    private User assignedBy; // Owner yang melakukan assign

    private LocalDateTime assignedAt;

    @Column(columnDefinition = "TEXT")
    private String fotoBarangDiturunkan; // Path file foto bukti dari HP

    @Column(columnDefinition = "TEXT")
    private String fotoSuratJalan; // Path file foto surat jalan dari HP

    private LocalDateTime waktuTerkirim;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalNominal;

    @Column(columnDefinition = "TEXT")
    private String catatan;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "orderSewa", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<OrderSewaDetail> orderSewaDetails;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_invoice", length = 20)
    private StatusInvoice statusInvoice = StatusInvoice.UNPAID; // Default UNPAID

    public StatusInvoice getStatusInvoice() {
        return statusInvoice;
    }

    public void setStatusInvoice(StatusInvoice statusInvoice) {
        this.statusInvoice = statusInvoice;
    }
}