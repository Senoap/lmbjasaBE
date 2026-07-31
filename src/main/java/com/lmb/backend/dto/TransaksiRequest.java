package com.lmb.backend.dto;

import com.lmb.backend.enums.MetodePembayaran;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransaksiRequest {
    @NotNull(message = "Invoice ID wajib diisi")
    private Long invoiceId;

    @NotNull(message = "Jumlah bayar wajib diisi")
    private BigDecimal jumlahBayar;

    @NotNull(message = "Metode pembayaran wajib diisi")
    private MetodePembayaran metodePembayaran;
}