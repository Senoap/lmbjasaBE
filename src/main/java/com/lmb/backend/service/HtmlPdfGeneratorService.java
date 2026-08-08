package com.lmb.backend.service;

import com.lmb.backend.entity.CompanyProfile;
import com.lmb.backend.entity.Invoice;
import com.lmb.backend.entity.PdfSettings;
import com.lmb.backend.repository.CompanyProfileRepository;
import com.lmb.backend.repository.InvoiceRepository;
import com.lmb.backend.repository.PdfSettingsRepository;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.ByteArrayOutputStream;

@Service
public class HtmlPdfGeneratorService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private CompanyProfileRepository companyProfileRepository;

    @Autowired
    private PdfSettingsRepository pdfSettingsRepository;

    @Autowired
    private SpringTemplateEngine templateEngine;

    public byte[] generateInvoiceFromTemplate(Long invoiceId) {
        // 1. Ambil data Invoice berdasarkan ID
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice tidak ditemukan"));

        // 2. Ambil Profil Perusahaan
        CompanyProfile company = companyProfileRepository.findAll().stream().findFirst()
                .orElseGet(CompanyProfile::new);

        // 3. Ambil Pengaturan PDF khusus "INVOICE" dari database
        PdfSettings settings = pdfSettingsRepository.findByDocumentType("INVOICE")
                .orElseGet(PdfSettings::new);

        // 4. Masukkan data ke Context Thymeleaf
        Context context = new Context();
        context.setVariable("invoice", invoice);
        context.setVariable("order", invoice.getOrderSewa());
        context.setVariable("company", company);
        context.setVariable("settings", settings); // 👈 Agar template HTML bisa baca setting

        // 5. Render file HTML menjadi String
        String htmlContent = templateEngine.process("pdf/invoice-template", context);

        // 6. Konversi HTML string ke PDF pakai OpenHTMLtoPDF
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(htmlContent, null);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Gagal merender PDF dari template HTML: " + e.getMessage(), e);
        }
    }
}