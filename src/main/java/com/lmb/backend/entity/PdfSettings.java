package com.lmb.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tbl_pdf_settings")
@Data
public class PdfSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "document_type", nullable = false, unique = true)
    private String documentType; // 'INVOICE' atau 'SURAT_JALAN'

    @Column(name = "paper_size")
    private String paperSize = "A4";

    @Column(name = "orientation")
    private String orientation = "portrait";

    @Column(name = "margin_top")
    private String marginTop = "20";

    @Column(name = "margin_bottom")
    private String marginBottom = "20";

    @Column(name = "margin_left")
    private String marginLeft = "20";

    @Column(name = "margin_right")
    private String marginRight = "20";

    @Column(name = "show_watermark")
    private boolean showWatermark = true;

    @Column(name = "watermark_text")
    private String watermarkText = "LUNAS";

    @Column(name = "include_signature")
    private boolean includeSignature = true;

    // Master & Sub Checkboxes
    @Column(name = "include_header")
    private boolean includeHeader = true;

    @Column(name = "include_body")
    private boolean includeBody = true;

    @Column(name = "include_footer")
    private boolean includeFooter = true;

    @Column(name = "show_logo")
    private boolean showLogo = true;

    @Column(name = "show_company_name")
    private boolean showCompanyName = true;

    @Column(name = "show_company_address")
    private boolean showCompanyAddress = true;

    @Column(name = "show_customer_name")
    private boolean showCustomerName = true;

    @Column(name = "show_tipe_pelanggan")
    private boolean showTipePelanggan = true;

    @Column(name = "show_tanggal_acara")
    private boolean showTanggalAcara = true;

    @Column(name = "show_alamat_acara")
    private boolean showAlamatAcara = true;

    @Column(name = "show_due_date")
    private boolean showDueDate = true;

    @Column(name = "show_notes")
    private boolean showNotes = true;

    @Column(name = "show_signature")
    private boolean showSignature = true;
}