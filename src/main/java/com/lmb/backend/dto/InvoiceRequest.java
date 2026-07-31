package com.lmb.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InvoiceRequest {
    @NotNull(message = "Order sewa ID wajib diisi")
    private Long orderSewaId;

    @NotBlank(message = "Nomor invoice wajib diisi")
    private String noInvoice;

    private LocalDateTime jatuhTempo;
}