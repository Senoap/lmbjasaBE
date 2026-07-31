package com.lmb.backend.controller;

import com.lmb.backend.dto.CompanyProfileRequest;
import com.lmb.backend.entity.CompanyProfile;
import com.lmb.backend.service.CompanyProfileService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/company-profile") // Otomatis menjadi /api/v1/company-profile
public class CompanyProfileController {

    @Autowired
    private CompanyProfileService companyProfileService;

    // Mendapatkan informasi profil perusahaan
    @GetMapping
    public ResponseEntity<CompanyProfile> getProfile() {
        return ResponseEntity.ok(companyProfileService.getProfile());
    }

    // Mengubah/Mengatur informasi profil perusahaan
    @PutMapping
    public ResponseEntity<?> updateProfile(
            @RequestParam Long userId,
            @Valid @RequestBody CompanyProfileRequest request) {
        try {
            CompanyProfile updated = companyProfileService.updateProfile(userId, request);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Akses Ditolak")) {
                return ResponseEntity.status(403).body(e.getMessage());
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}