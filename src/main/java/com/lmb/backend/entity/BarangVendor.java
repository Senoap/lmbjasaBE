package com.lmb.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "tbl_barang_vendor")
@Data
public class BarangVendor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "barang_id", nullable = false)
    private Barang barang;

    @ManyToOne
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @Column(name = "harga_modal_vendor", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaModalVendor;

    @Column(columnDefinition = "TEXT")
    private String keterangan;
}