package com.lmb.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PdfPreviewResponseDTO {
    private String nomorDokumen;
    private String namaPelanggan;
    private String tipePelanggan;
    private LocalDate tanggalAcara;
    private String alamatAcara;
    private String dueDate;
    private List<ItemPreview> items;

    public static class ItemPreview {
        private String keterangan;
        private String total;

        public ItemPreview(String keterangan, String total) {
            this.keterangan = keterangan;
            this.total = total;
        }

        public String getKeterangan() { return keterangan; }
        public String getTotal() { return total; }
    }

    // --- Getters & Setters ---
    public String getNomorDokumen() { return nomorDokumen; }
    public void setNomorDokumen(String nomorDokumen) { this.nomorDokumen = nomorDokumen; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getTipePelanggan() { return tipePelanggan; }
    public void setTipePelanggan(String tipePelanggan) { this.tipePelanggan = tipePelanggan; }

    public LocalDate getTanggalAcara() { return tanggalAcara; }
    public void setTanggalAcara(LocalDate tanggalAcara) { this.tanggalAcara = tanggalAcara; }

    public String getAlamatAcara() { return alamatAcara; }
    public void setAlamatAcara(String alamatAcara) { this.alamatAcara = alamatAcara; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public List<ItemPreview> getItems() { return items; }
    public void setItems(List<ItemPreview> items) { this.items = items; }
}