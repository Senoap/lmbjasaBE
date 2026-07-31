package com.lmb.backend.controller;

import com.lmb.backend.entity.Pelanggan;
import com.lmb.backend.entity.Vendor;
import com.lmb.backend.repository.PelangganRepository;
import com.lmb.backend.repository.VendorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pemesan") // Base URL: /pemesan
public class PemesanController {

    @Autowired
    private PelangganRepository pelangganRepository;

    @Autowired
    private VendorRepository vendorRepository;

    // ==========================================
    // ENDPOINT PELANGGAN
    // ==========================================

    // Ambil semua data pelanggan
    @GetMapping("/pelanggan")
    public List<Pelanggan> getAllPelanggan() {
        return pelangganRepository.findAll();
    }

    // Tambah pelanggan baru
    @PostMapping("/pelanggan")
    public ResponseEntity<?> createPelanggan(@RequestBody Pelanggan pelanggan) {
        Pelanggan saved = pelangganRepository.save(pelanggan);
        return ResponseEntity.ok(saved);
    }

    // ==========================================
    // ENDPOINT VENDOR
    // ==========================================

    // Ambil semua data vendor
    @GetMapping("/vendor")
    public List<Vendor> getAllVendor() {
        return vendorRepository.findAll();
    }

    // Tambah vendor baru
    @PostMapping("/vendor")
    public ResponseEntity<?> createVendor(@RequestBody Vendor vendor) {
        Vendor saved = vendorRepository.save(vendor);
        return ResponseEntity.ok(saved);
    }
}