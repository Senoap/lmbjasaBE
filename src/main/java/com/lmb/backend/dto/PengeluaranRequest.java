package com.lmb.backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PengeluaranRequest {
    private Long vendorId; // Opsional

    @NotNull(message = "Jumlah pengeluaran wajib diisi")
    private BigDecimal jumlah;

    private String kategori;
    private String keterangan;
}