package com.lmb.backend.dto;

import com.lmb.backend.enums.TipePelanggan;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class OrderSewaResponseDTO {
    private Long id;
    private String nomorOrder;
    private LocalDate tanggalSewa;
    private LocalDate tanggalAcara;
    private LocalDate tanggalOrder;
    private String alamatAcara;
    private String pic;
    private String catatan;
    private Integer lamaSewa;
    private BigDecimal totalNominal;
    private String statusOrder;
    private TipePelanggan tipePelanggan;

    private Long pelangganId;
    private Long vendorId;

    private PelangganInfo pelanggan;
    private VendorInfo vendor;
    private List<OrderSewaDetailResponseDTO> orderSewaDetails;

    // 👈 Tambahkan field petugas di sini
    private UserInfo petugas1;
    private UserInfo petugas2;

    private String nomorInvoice;

    // ================= Getters & Setters Utama =================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNomorOrder() { return nomorOrder; }
    public void setNomorOrder(String nomorOrder) { this.nomorOrder = nomorOrder; }

    public LocalDate getTanggalSewa() { return tanggalSewa; }
    public void setTanggalSewa(LocalDate tanggalSewa) { this.tanggalSewa = tanggalSewa; }

    public LocalDate getTanggalAcara() { return tanggalAcara; }
    public void setTanggalAcara(LocalDate tanggalAcara) { this.tanggalAcara = tanggalAcara; }

    public LocalDate getTanggalOrder() { return tanggalOrder; }
    public void setTanggalOrder(LocalDate tanggalOrder) { this.tanggalOrder = tanggalOrder; }

    public String getAlamatAcara() { return alamatAcara; }
    public void setAlamatAcara(String alamatAcara) { this.alamatAcara = alamatAcara; }

    public String getPic() { return pic; }
    public void setPic(String pic) { this.pic = pic; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public Integer getLamaSewa() { return lamaSewa; }
    public void setLamaSewa(Integer lamaSewa) { this.lamaSewa = lamaSewa; }

    public BigDecimal getTotalNominal() { return totalNominal; }
    public void setTotalNominal(BigDecimal totalNominal) { this.totalNominal = totalNominal; }

    public String getStatusOrder() { return statusOrder; }
    public void setStatusOrder(String statusOrder) { this.statusOrder = statusOrder; }

    public TipePelanggan getTipePelanggan() { return tipePelanggan; }
    public void setTipePelanggan(TipePelanggan tipePelanggan) { this.tipePelanggan = tipePelanggan; }

    public Long getPelangganId() { return pelangganId; }
    public void setPelangganId(Long pelangganId) { this.pelangganId = pelangganId; }

    public Long getVendorId() { return vendorId; }
    public void setVendorId(Long vendorId) { this.vendorId = vendorId; }

    public PelangganInfo getPelanggan() { return pelanggan; }
    public void setPelanggan(PelangganInfo pelanggan) { this.pelanggan = pelanggan; }

    public VendorInfo getVendor() { return vendor; }
    public void setVendor(VendorInfo vendor) { this.vendor = vendor; }

    public List<OrderSewaDetailResponseDTO> getOrderSewaDetails() { return orderSewaDetails; }
    public void setOrderSewaDetails(List<OrderSewaDetailResponseDTO> orderSewaDetails) { this.orderSewaDetails = orderSewaDetails; }

    // 👈 Getter & Setter untuk Petugas
    public UserInfo getPetugas1() { return petugas1; }
    public void setPetugas1(UserInfo petugas1) { this.petugas1 = petugas1; }

    public UserInfo getPetugas2() { return petugas2; }
    public void setPetugas2(UserInfo petugas2) { this.petugas2 = petugas2; }

    public String getNomorInvoice() {
        return nomorInvoice;
    }

    public void setNomorInvoice(String nomorInvoice) {
        this.nomorInvoice = nomorInvoice;
    }


    // ================= Inner Classes (Wajib di dalam kurung kurawal utama class OrderSewaResponseDTO) =================

    public static class UserInfo {
        private Long id;
        private String namaLengkap;
        private String username;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getNamaLengkap() { return namaLengkap; }
        public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
    }

    public static class PelangganInfo {
        private Long id;
        private String namaPelanggan;
        private String kontak;
        private String alamat;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getNamaPelanggan() { return namaPelanggan; }
        public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }
        public String getKontak() { return kontak; }
        public void setKontak(String kontak) { this.kontak = kontak; }
        public String getAlamat() { return alamat; }
        public void setAlamat(String alamat) { this.alamat = alamat; }
    }

    public static class VendorInfo {
        private Long id;
        private String namaVendor;
        private String kontak;
        private String alamat;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getNamaVendor() { return namaVendor; }
        public void setNamaVendor(String namaVendor) { this.namaVendor = namaVendor; }
        public String getKontak() { return kontak; }
        public void setKontak(String kontak) { this.kontak = kontak; }
        public String getAlamat() { return alamat; }
        public void setAlamat(String alamat) { this.alamat = alamat; }
    }

    public static class OrderSewaDetailResponseDTO {
        private Long id;
        private Long barangId;
        private Integer jumlahSewa;
        private BarangInfo barang;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getBarangId() { return barangId; }
        public void setBarangId(Long barangId) { this.barangId = barangId; }
        public Integer getJumlahSewa() { return jumlahSewa; }
        public void setJumlahSewa(Integer jumlahSewa) { this.jumlahSewa = jumlahSewa; }
        public BarangInfo getBarang() { return barang; }
        public void setBarang(BarangInfo barang) { this.barang = barang; }

        public static class BarangInfo {
            private Long id;
            private String namaBarang;

            public Long getId() { return id; }
            public void setId(Long id) { this.id = id; }
            public String getNamaBarang() { return namaBarang; }
            public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }
        }
    }
}