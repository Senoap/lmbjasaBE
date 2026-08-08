package com.lmb.backend.controller;

import com.lmb.backend.entity.PdfSettings;
import com.lmb.backend.service.PdfSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pdf-settings")
public class PdfSettingsController {

    @Autowired
    private PdfSettingsService pdfSettingsService;

    // Endpoint GET: Mengambil pengaturan berdasarkan jenis dokumen (?type=INVOICE / ?type=SURAT_JALAN)
    @GetMapping
    public ResponseEntity<PdfSettings> getSettings(@RequestParam(defaultValue = "INVOICE") String type) {
        PdfSettings settings = pdfSettingsService.getSettingsByType(type);
        return ResponseEntity.ok(settings);
    }

    // Endpoint PUT: Memperbarui pengaturan berdasarkan jenis dokumen
    @PutMapping
    public ResponseEntity<PdfSettings> updateSettings(
            @RequestParam(defaultValue = "INVOICE") String type,
            @RequestParam Long userId, // Parameter opsional untuk validasi admin jika diperlukan
            @RequestBody PdfSettings request) {

        // Di sini bisa ditambahkan validasi role admin berdasarkan userId jika diperlukan
        PdfSettings updated = pdfSettingsService.updateSettings(type, request);
        return ResponseEntity.ok(updated);
    }
}