package com.lmb.backend.controller;

import com.lmb.backend.dto.BarangRequest;
import com.lmb.backend.entity.Barang;
import com.lmb.backend.service.BarangService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/barang") // Otomatis menjadi /api/v1/barang
public class BarangController {

    @Autowired
    private BarangService barangService;

    @GetMapping
    public List<Barang> getAllBarang() {
        return barangService.getAllBarang();
    }

    @PostMapping
    public ResponseEntity<?> createBarang(@Valid @RequestBody BarangRequest request) {
        try {
            Barang saved = barangService.createBarang(request);
            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Barang> getBarangById(@PathVariable Long id) {
        try {
            Barang barang = barangService.getBarangById(id);
            return ResponseEntity.ok(barang);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBarang(@PathVariable Long id, @Valid @RequestBody BarangRequest request) {
        try {
            Barang updated = barangService.updateBarang(id, request);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBarang(@PathVariable Long id) {
        try {
            barangService.deleteBarang(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}