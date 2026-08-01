package com.lmb.backend.dto;

import com.lmb.backend.enums.TipePelanggan;
import com.lmb.backend.enums.TipePemesan;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class OrderSewaRequest {
    @NotNull(message = "Tipe pelanggan wajib diisi")
    private TipePelanggan tipePelanggan; // PERORANGAN atau EVENT_ORGANIZER

    private String statusData; // "LAMA" atau "BARU"

    private Long pelangganId;
    private Long vendorId;

    // Field untuk data baru jika diinput manual
    private String namaBaru;
    private String kontakBaru;
    private String alamatBaru;

    @NotNull(message = "Tanggal order wajib diisi")
    private LocalDate tanggalOrder;

    @NotNull(message = "Tanggal acara wajib diisi")
    private LocalDate tanggalAcara;

    private BigDecimal totalNominal;
    private String catatan;
    private String pic;
    private String alamatAcara;
    private List<ItemOrderRequest> items;
    private Integer lamaSewa;

    @Data
    public static class ItemOrderRequest {
        private Long barangId;
        private Integer jumlahSewa;
    }
    // Di dalam OrderSewaRequest.java
    private Integer jatuhTempoHari; // Opsional, default nanti di-set 3 hari

    public Integer getJatuhTempoHari() {
        return jatuhTempoHari;
    }

    public void setJatuhTempoHari(Integer jatuhTempoHari) {
        this.jatuhTempoHari = jatuhTempoHari;
    }
}