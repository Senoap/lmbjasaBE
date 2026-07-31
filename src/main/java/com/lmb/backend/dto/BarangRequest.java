package com.lmb.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class BarangRequest {
    @NotBlank(message = "Nama barang tidak boleh kosong")
    private String namaBarang;

    private String kategori;

    @NotNull(message = "Stok internal wajib diisi")
    private Integer stokInternal;

    @NotNull(message = "Harga sewa per hari wajib diisi")
    private BigDecimal hargaSewaPerHari;

    private String deskripsi;
}