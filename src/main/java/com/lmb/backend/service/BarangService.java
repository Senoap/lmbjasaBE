package com.lmb.backend.service;

import com.lmb.backend.dto.BarangRequest;
import com.lmb.backend.entity.Barang;
import com.lmb.backend.repository.BarangRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BarangService {

    @Autowired
    private BarangRepository barangRepository;

    public List<Barang> getAllBarang() {
        return barangRepository.findAll();
    }

    public Barang getBarangById(Long id) {
        return barangRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Barang dengan ID " + id + " tidak ditemukan"));
    }

    // Menggunakan DTO Request untuk mapping data
    public Barang createBarang(BarangRequest request) {
        Barang barang = new Barang();
        barang.setNamaBarang(request.getNamaBarang());
        barang.setKategori(request.getKategori() != null ? request.getKategori() : "Umum");
        barang.setStokInternal(request.getStokInternal());
        barang.setHargaSewaPerHari(request.getHargaSewaPerHari());
        barang.setDeskripsi(request.getDeskripsi());

        return barangRepository.save(barang);
    }

    @Transactional
    public void deleteBarang(Long id) {
        if (!barangRepository.existsById(id)) {
            throw new RuntimeException("Barang tidak ditemukan untuk dihapus");
        }
        barangRepository.deleteById(id);
    }

    public Barang updateBarang(Long id, BarangRequest request) {
        // 1. Cari dulu apakah barangnya ada
        Barang barang = getBarangById(id); // atau barangRepository.findById(id).orElseThrow(...)

        // 2. Update field-nya dengan data baru dari request
        barang.setNamaBarang(request.getNamaBarang());
        barang.setKategori(request.getKategori());
        barang.setStokInternal(request.getStokInternal());
        barang.setHargaSewaPerHari(request.getHargaSewaPerHari());
        barang.setDeskripsi(request.getDeskripsi());

        // 3. Simpan kembali ke database
        return barangRepository.save(barang);
    }
}