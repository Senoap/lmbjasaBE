package com.lmb.backend.dto;

import com.lmb.backend.enums.StatusInvoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class InvoiceResponseDTO {
    private Long id;
    private String noInvoice;
    private StatusInvoice statusInvoice;
    private Long orderSewaId;
    private String namaPelanggan;
    private LocalDate tanggalAcara;
    private LocalDateTime jatuhTempo; // 👈 WAJIB ADA: Field untuk tanggal jatuh tempo
    private BigDecimal totalTagihan;
    private String status;
    private LocalDateTime tanggalDibuat;
    private String tipePelanggan;
    private String alamatAcara;

    private OrderSewaResponseDTO orderSewa;

    // Constructor kosong
    public InvoiceResponseDTO() {}

    // --- GETTERS & SETTERS ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNoInvoice() { return noInvoice; }
    public void setNoInvoice(String noInvoice) { this.noInvoice = noInvoice; }

    public StatusInvoice getStatusInvoice() { return statusInvoice; }
    public void setStatusInvoice(StatusInvoice statusInvoice) { this.statusInvoice = statusInvoice; }

    public Long getOrderSewaId() { return orderSewaId; }
    public void setOrderSewaId(Long orderSewaId) { this.orderSewaId = orderSewaId; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public LocalDate getTanggalAcara() { return tanggalAcara; }
    public void setTanggalAcara(LocalDate tanggalAcara) { this.tanggalAcara = tanggalAcara; }

    // 👇 WAJIB ADA: Getter & Setter Jatuh Tempo
    public LocalDateTime getJatuhTempo() { return jatuhTempo; }
    public void setJatuhTempo(LocalDateTime jatuhTempo) { this.jatuhTempo = jatuhTempo; }

    public BigDecimal getTotalTagihan() { return totalTagihan; }
    public void setTotalTagihan(BigDecimal totalTagihan) { this.totalTagihan = totalTagihan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getTanggalDibuat() { return tanggalDibuat; }
    public void setTanggalDibuat(LocalDateTime tanggalDibuat) { this.tanggalDibuat = tanggalDibuat; }

    public String getTipePelanggan() { return tipePelanggan; }
    public void setTipePelanggan(String tipePelanggan) { this.tipePelanggan = tipePelanggan; }

    public String getAlamatAcara() { return alamatAcara; }
    public void setAlamatAcara(String alamatAcara) { this.alamatAcara = alamatAcara; }

    public OrderSewaResponseDTO getOrderSewa() { return orderSewa; }
    public void setOrderSewa(OrderSewaResponseDTO orderSewa) { this.orderSewa = orderSewa; }
}