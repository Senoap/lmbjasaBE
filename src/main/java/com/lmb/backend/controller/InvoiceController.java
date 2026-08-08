package com.lmb.backend.controller;

import com.lmb.backend.dto.InvoiceResponseDTO;
import com.lmb.backend.dto.PdfPreviewResponseDTO;
import com.lmb.backend.entity.Invoice;
import com.lmb.backend.entity.OrderSewa;
import com.lmb.backend.enums.StatusInvoice;
import com.lmb.backend.repository.InvoiceRepository;
import com.lmb.backend.service.InvoiceService;
import com.lmb.backend.service.PdfGeneratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/invoice")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private PdfGeneratorService pdfGeneratorService;
    // 1. Menampilkan list invoice
    @GetMapping
    public ResponseEntity<List<InvoiceResponseDTO>> getAllInvoices() {
        List<InvoiceResponseDTO> invoices = invoiceService.getAllInvoices();
        return ResponseEntity.ok(invoices);
    }

    // 2. Endpoint Sample Preview untuk Pengaturan PDF (Sinkron dengan DB)
    @GetMapping("/sample-preview")
    public ResponseEntity<PdfPreviewResponseDTO> getSamplePreview(@RequestParam(defaultValue = "INVOICE") String type) {
        Invoice sampleInvoice = invoiceRepository.findAll().stream()
                .findFirst()
                .orElse(null);

        PdfPreviewResponseDTO dto = new PdfPreviewResponseDTO();

        if (sampleInvoice != null) {
            dto.setNomorDokumen(sampleInvoice.getNoInvoice() != null ? sampleInvoice.getNoInvoice() : (type.equals("INVOICE") ? "#INV-SAMPLE" : "#SJ-SAMPLE"));
            dto.setTanggalAcara(sampleInvoice.getOrderSewa() != null ? sampleInvoice.getOrderSewa().getTanggalAcara() : LocalDate.now());
            dto.setAlamatAcara(sampleInvoice.getOrderSewa() != null ? sampleInvoice.getOrderSewa().getAlamatAcara() : "Jl. Contoh Alamat No. 123");

            OrderSewa order = sampleInvoice.getOrderSewa();
            String namaPihak = "Bpk. Budi (Contoh)";
            if (order != null) {
                if (order.getPelanggan() != null) {
                    namaPihak = order.getPelanggan().getNamaPelanggan();
                    dto.setTipePelanggan("PERORANGAN");
                } else if (order.getVendor() != null) {
                    namaPihak = order.getVendor().getNamaVendor();
                    dto.setTipePelanggan("VENDOR / EO");
                }
            }
            dto.setNamaPelanggan(namaPihak);
            dto.setDueDate(sampleInvoice.getJatuhTempo() != null ? sampleInvoice.getJatuhTempo().toLocalDate().toString() : "15/08/2026");

            if (order != null && order.getOrderSewaDetails() != null && !order.getOrderSewaDetails().isEmpty()) {
                List<PdfPreviewResponseDTO.ItemPreview> items = order.getOrderSewaDetails().stream().map(detail -> {
                    String namaBarang = (detail.getBarang() != null) ? detail.getBarang().getNamaBarang() : "Alat Pesta";
                    String keteranganVal = namaBarang + " (" + detail.getJumlahSewa() + " Unit)";
                    String totalVal = type.equals("INVOICE") ? ("Rp " + detail.getSubtotal()) : (detail.getJumlahSewa() + " Unit");
                    return new PdfPreviewResponseDTO.ItemPreview(keteranganVal, totalVal);
                }).collect(Collectors.toList());
                dto.setItems(items);
            } else {
                dto.setItems(List.of(new PdfPreviewResponseDTO.ItemPreview("Sewa Alat Pesta (Paket A)", type.equals("INVOICE") ? "Rp 5.000.000" : "2 Unit")));
            }
        } else {
            dto.setNomorDokumen(type.equals("INVOICE") ? "#INV-SAMPLE" : "#SJ-SAMPLE");
            dto.setNamaPelanggan("Bpk. Budi (Contoh)");
            dto.setTipePelanggan("VIP / Korporat");
            dto.setTanggalAcara(LocalDate.now());
            dto.setAlamatAcara("Gedung Serbaguna Jakarta");
            dto.setDueDate("15/08/2026");
            dto.setItems(List.of(new PdfPreviewResponseDTO.ItemPreview("Sewa Alat Pesta (Paket A)", type.equals("INVOICE") ? "Rp 5.000.000" : "2 Unit")));
        }

        return ResponseEntity.ok(dto);
    }

    // 3. Mengubah status invoice
    @PatchMapping("/{id}/status")
    public ResponseEntity<InvoiceResponseDTO> updateStatusInvoice(
            @PathVariable Long id,
            @RequestParam StatusInvoice statusInvoice
    ) {
        InvoiceResponseDTO response = invoiceService.updateStatusAndGenerateInvoice(id, statusInvoice);
        return ResponseEntity.ok(response);
    }

    // 4. Endpoint Update Jatuh Tempo
    @PatchMapping("/{id}/jatuh-tempo")
    public ResponseEntity<InvoiceResponseDTO> updateJatuhTempo(
            @PathVariable Long id,
            @RequestParam Integer hari
    ) {
        InvoiceResponseDTO response = invoiceService.updateJatuhTempo(id, hari);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/download-pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        try {
            byte[] pdfBytes = pdfGeneratorService.generateInvoicePdf(id);

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "Invoice-" + id + ".pdf");

            return new ResponseEntity<>(pdfBytes, headers, org.springframework.http.HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}