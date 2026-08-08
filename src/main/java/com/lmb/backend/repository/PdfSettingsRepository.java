package com.lmb.backend.repository;

import com.lmb.backend.entity.PdfSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PdfSettingsRepository extends JpaRepository<PdfSettings, Long> {
    // Method untuk mencari pengaturan berdasarkan jenis dokumennya
    Optional<PdfSettings> findByDocumentType(String documentType);
}