package com.lmb.backend.controller;

import com.lmb.backend.dto.InvoiceResponseDTO;
import com.lmb.backend.enums.StatusInvoice;
import com.lmb.backend.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/invoice")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    // 1. Menampilkan list invoice (Otomatis mengambil order SELESAI masuk tbl_invoice dengan noInvoice = null)
    @GetMapping
    public ResponseEntity<List<InvoiceResponseDTO>> getAllInvoices() {
        List<InvoiceResponseDTO> invoices = invoiceService.getAllInvoices();
        return ResponseEntity.ok(invoices);
    }

    // 2. Mengubah status invoice (Jika diubah ke PROCESSINGPAID, nomor invoice otomatis ter-generate)
    @PatchMapping("/{id}/status")
    public ResponseEntity<InvoiceResponseDTO> updateStatusInvoice(
            @PathVariable Long id,
            @RequestParam StatusInvoice statusInvoice
    ) {
        InvoiceResponseDTO response = invoiceService.updateStatusAndGenerateInvoice(id, statusInvoice);
        return ResponseEntity.ok(response);
    }

    // 3. Endpoint Update Jatuh Tempo
    @PatchMapping("/{id}/jatuh-tempo")
    public ResponseEntity<InvoiceResponseDTO> updateJatuhTempo(
            @PathVariable Long id,
            @RequestParam Integer hari
    ) {
        InvoiceResponseDTO response = invoiceService.updateJatuhTempo(id, hari);
        return ResponseEntity.ok(response);
    }
}