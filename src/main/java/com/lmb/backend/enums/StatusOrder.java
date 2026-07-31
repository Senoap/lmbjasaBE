package com.lmb.backend.enums;

public enum StatusOrder {
    BARU,
    KONFIRMASI, //ketika ingin melakukan pengiriman
    DIKIRIM, //sedang dalam pengiriman oleh oprasional
    TERKIRIM, //barang telah tiba dan oprasional telah mengambil foto pengiriman tiba dan ttd surat jalan
    PENGAMBILAN, //barang dilakukan pengambilan ketika acara selesai
    SELESAI, //barang sudah diambil dan sudah ada digudang, secara otomatis invoice terbentuk
    DIBATALKAN
}