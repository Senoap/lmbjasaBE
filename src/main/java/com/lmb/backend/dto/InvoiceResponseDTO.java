package com.lmb.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class InvoiceResponseDTO {
    private Long id;
    private String noInvoice;
    private Long orderSewaId;
    private String namaPelanggan;
    private LocalDate tanggalAcara; // 👈 Pastikan field ini ada
    private BigDecimal totalTagihan;
    private String status;
    private LocalDateTime tanggalDibuat;

    // Constructor kosong
    public InvoiceResponseDTO() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNoInvoice() { return noInvoice; }
    public void setNoInvoice(String noInvoice) { this.noInvoice = noInvoice; }

    public Long getOrderSewaId() { return orderSewaId; }
    public void setOrderSewaId(Long orderSewaId) { this.orderSewaId = orderSewaId; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public LocalDate getTanggalAcara() { return tanggalAcara; }
    public void setTanggalAcara(LocalDate tanggalAcara) { this.tanggalAcara = tanggalAcara; }

    public BigDecimal getTotalTagihan() { return totalTagihan; }
    public void setTotalTagihan(BigDecimal totalTagihan) { this.totalTagihan = totalTagihan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getTanggalDibuat() { return tanggalDibuat; }
    public void setTanggalDibuat(LocalDateTime tanggalDibuat) { this.tanggalDibuat = tanggalDibuat; }
}