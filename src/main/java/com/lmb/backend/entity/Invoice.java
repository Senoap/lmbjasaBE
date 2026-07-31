package com.lmb.backend.entity;

import com.lmb.backend.enums.StatusInvoice;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_invoice")
@Data
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_sewa_id", nullable = false)
    private OrderSewa orderSewa;

    @Column(nullable = false, unique = true, length = 50)
    private String noInvoice;

    @Column(name = "tanggal_invoice")
    private LocalDateTime tanggalInvoice = LocalDateTime.now();

    @Column(name = "jatuh_tempo")
    private LocalDateTime jatuhTempo;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private StatusInvoice statusInvoice = StatusInvoice.UNPAID; // UNPAID, PAID, OVERDUE

    @Column(name = "total_tagihan", precision = 15, scale = 2)
    private BigDecimal totalTagihan;
}