package com.lmb.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VendorRequest {
    @NotBlank(message = "Nama vendor wajib diisi")
    private String namaVendor;

    private String kategoriVendor;
    private String kontak;
    private String alamat;
}