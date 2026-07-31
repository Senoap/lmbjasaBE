package com.lmb.backend.dto;

public class OrderSewaDetailResponseDTO {
    private Long id;
    private String namaBarang; // Sesuaikan dengan atribut di entity detail Anda (misal: nama barang atau nama produk)
    private Integer jumlah;    // Sesuaikan dengan atribut jumlah/qty di entity detail Anda

    // Constructors
    public OrderSewaDetailResponseDTO() {}

    // Getters dan Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }
    public Integer getJumlah() { return jumlah; }
    public void setJumlah(Integer jumlah) { this.jumlah = jumlah; }
}