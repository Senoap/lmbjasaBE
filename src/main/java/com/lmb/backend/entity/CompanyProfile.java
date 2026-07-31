package com.lmb.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tbl_company_profile")
@Data
public class CompanyProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String namaPerusahaan;

    @Column(columnDefinition = "TEXT")
    private String alamat;

    private String telepon;
    private String email;
    private String logoUrl;

    private String signatureUrl;

    @Column(columnDefinition = "TEXT")
    private String catatanFooterInvoice;

    @Column(columnDefinition = "TEXT")
    private String catatanFooterSuratJalan;
}