package com.lmb.backend.dto;

import com.lmb.backend.enums.TipePelanggan;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PelangganRequest {
    @NotBlank(message = "Nama pelanggan wajib diisi")
    private String namaPelanggan;

    private TipePelanggan tipePelanggan = TipePelanggan.PERORANGAN;
    private String kontak;
    private String alamat;
}