package com.lmb.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonBackReference; // Gunakan BackReference untuk mencegah infinite loop JSON

@Entity
@Table(name = "tbl_order_sewa_detail")
@Data
public class OrderSewaDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_sewa_id", nullable = false)
    @JsonBackReference // 👈 Ubah jadi JsonBackReference agar pasangan dari @JsonManagedReference di OrderSewa cocok
    private OrderSewa orderSewa;

    @ManyToOne
    @JoinColumn(name = "barang_id", nullable = false)
    private Barang barang;

    @ManyToOne
    @JoinColumn(name = "vendor_sumber_id")
    private Vendor vendorSumber; // Sumber vendor jika mengambil dari luar

    @Column(nullable = false)
    private Integer jumlahSewa;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaSatuan;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "lama_sewa")
    private Integer lamaSewa;
}