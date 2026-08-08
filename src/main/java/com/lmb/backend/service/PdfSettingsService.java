package com.lmb.backend.service;

import com.lmb.backend.entity.PdfSettings;
import com.lmb.backend.repository.PdfSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PdfSettingsService {

    @Autowired
    private PdfSettingsRepository pdfSettingsRepository;

    public PdfSettings getSettingsByType(String documentType) {
        return pdfSettingsRepository.findByDocumentType(documentType)
                .orElseGet(() -> {
                    PdfSettings defaultSettings = new PdfSettings();
                    defaultSettings.setDocumentType(documentType.toUpperCase());
                    return pdfSettingsRepository.save(defaultSettings);
                });
    }

    public PdfSettings updateSettings(String documentType, PdfSettings newSettingsData) {
        PdfSettings existing = getSettingsByType(documentType);

        existing.setPaperSize(newSettingsData.getPaperSize());
        existing.setOrientation(newSettingsData.getOrientation());
        existing.setMarginTop(newSettingsData.getMarginTop());
        existing.setMarginBottom(newSettingsData.getMarginBottom());
        existing.setMarginLeft(newSettingsData.getMarginLeft());
        existing.setMarginRight(newSettingsData.getMarginRight());
        existing.setShowWatermark(newSettingsData.isShowWatermark());
        existing.setWatermarkText(newSettingsData.getWatermarkText());
        existing.setIncludeSignature(newSettingsData.isIncludeSignature());

        existing.setIncludeHeader(newSettingsData.isIncludeHeader());
        existing.setIncludeBody(newSettingsData.isIncludeBody());
        existing.setIncludeFooter(newSettingsData.isIncludeFooter());

        existing.setShowLogo(newSettingsData.isShowLogo());
        existing.setShowCompanyName(newSettingsData.isShowCompanyName());
        existing.setShowCompanyAddress(newSettingsData.isShowCompanyAddress());

        existing.setShowCustomerName(newSettingsData.isShowCustomerName());
        existing.setShowTipePelanggan(newSettingsData.isShowTipePelanggan());
        existing.setShowTanggalAcara(newSettingsData.isShowTanggalAcara());
        existing.setShowAlamatAcara(newSettingsData.isShowAlamatAcara());
        existing.setShowDueDate(newSettingsData.isShowDueDate());

        existing.setShowNotes(newSettingsData.isShowNotes());
        existing.setShowSignature(newSettingsData.isShowSignature());

        return pdfSettingsRepository.save(existing);
    }
}