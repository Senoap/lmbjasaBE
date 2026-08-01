package com.lmb.backend.dto;

import java.math.BigDecimal;

public class InvoiceListResponseDTO {
    private Long orderSewaId;
    private Long invoiceId; // Bernilai null jika belum disimpan ke tabel Invoice
    private String noInvoice; // Berisi "-" jika belum ada, atau nomor invoice jika sudah
    private String namaPelanggan;
    private BigDecimal totalTagihan;
    private String statusInvoice; // Contoh: "PENDING_INVOICE" atau "PROCESSINGPAID"
    private boolean isSaved; // Penanda apakah sudah tersimpan di database (true/false)

    // Constructor kosong
    public InvoiceListResponseDTO() {}

    // Getters dan Setters
    public Long getOrderSewaId() {
        return orderSewaId;
    }

    public void setOrderSewaId(Long orderSewaId) {
        this.orderSewaId = orderSewaId;
    }

    public Long getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(Long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getNoInvoice() {
        return noInvoice;
    }

    public void setNoInvoice(String noInvoice) {
        this.noInvoice = noInvoice;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public BigDecimal getTotalTagihan() {
        return totalTagihan;
    }

    public void setTotalTagihan(BigDecimal totalTagihan) {
        this.totalTagihan = totalTagihan;
    }

    public String getStatusInvoice() {
        return statusInvoice;
    }

    public void setStatusInvoice(String statusInvoice) {
        this.statusInvoice = statusInvoice;
    }

    public boolean isSaved() {
        return isSaved;
    }

    public void setSaved(boolean saved) {
        isSaved = saved;
    }
}