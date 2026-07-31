package com.lmb.backend.entity;

import com.lmb.backend.enums.TipePelanggan;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_pelanggan")
@Data
public class Pelanggan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String namaPelanggan;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TipePelanggan tipePelanggan = TipePelanggan.PERORANGAN; // PERORANGAN, ORGANISASI, EVENT_ORGANIZER

    @Column(length = 50)
    private String kontak;

    @Column(columnDefinition = "TEXT")
    private String alamat;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}