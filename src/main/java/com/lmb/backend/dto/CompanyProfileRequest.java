package com.lmb.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CompanyProfileRequest {
    @NotBlank(message = "Nama perusahaan tidak boleh kosong")
    private String namaPerusahaan;

    private String alamat;
    private String telepon;
    private String email;
    private String logoUrl;
    private String signatureUrl;
    private String catatanFooterInvoice;
    private String catatanFooterSuratJalan;
}