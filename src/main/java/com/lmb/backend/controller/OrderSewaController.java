package com.lmb.backend.controller;

import com.lmb.backend.dto.OrderSewaRequest;
import com.lmb.backend.dto.OrderSewaResponseDTO;
import com.lmb.backend.entity.OrderSewa;
import com.lmb.backend.enums.StatusOrder;
import com.lmb.backend.repository.OrderSewaRepository;
import com.lmb.backend.service.OrderSewaService;
import com.lmb.backend.service.PdfGeneratorService;
import com.lmb.backend.service.WhatsAppService;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/order-sewa") // Otomatis menjadi /api/v1/order-sewa
public class OrderSewaController {

    @Autowired
    private OrderSewaService orderSewaService;

    @Autowired
    private OrderSewaRepository orderSewaRepository;

    @Autowired
    private PdfGeneratorService pdfGeneratorService;

    @Autowired
    private WhatsAppService whatsAppService;

    @GetMapping
    public ResponseEntity<List<OrderSewaResponseDTO>> getAllOrders() {
        List<OrderSewaResponseDTO> listOrder = orderSewaService.getAllOrders();
        return ResponseEntity.ok(listOrder);
    }

    // Endpoint buat Order Baru (oleh Admin) menggunakan DTO & Validasi
    @PostMapping
    public ResponseEntity<?> createOrder(@Valid @RequestBody OrderSewaRequest request) {
        try {
            OrderSewa saved = orderSewaService.createOrder(request);
            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Endpoint Update Order Sewa
    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderSewaRequest request
    ) {
        try {
            OrderSewa updated = orderSewaService.updateOrder(id, request);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Endpoint Delete Order Sewa
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long id) {
        try {
            orderSewaService.deleteOrder(id);
            return ResponseEntity.ok("Order sewa berhasil dihapus.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 👷‍♂️ Endpoint Assign 2 Petugas (Petugas 2 dibuat required = false agar opsional)
    @PostMapping("/{id}/assign")
    public ResponseEntity<?> assignPetugas(
            @PathVariable Long id,
            @RequestParam Long ownerId,
            @RequestParam Long petugas1Id,
            @RequestParam(required = false) Long petugas2Id
    ) {
        try {
            OrderSewa updated = orderSewaService.assignPetugas(id, ownerId, petugas1Id, petugas2Id);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Akses ditolak") || e.getMessage().contains("Tidak Memiliki Akses")) {
                return ResponseEntity.status(403).body(e.getMessage());
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Endpoint Update Status ke TERKIRIM + Upload 2 Foto Bukti Lapangan dari HP
    @PostMapping("/{id}/terkirim")
    public ResponseEntity<?> updateTerkirim(
            @PathVariable Long id,
            @RequestParam("fotoBarang") MultipartFile fotoBarang,
            @RequestParam("fotoSuratJalan") MultipartFile fotoSuratJalan
    ) {
        try {
            OrderSewa saved = orderSewaService.updateTerkirim(id, fotoBarang, fotoSuratJalan);
            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @GetMapping("/{id}/download-invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long id) {
        byte[] pdfBytes = pdfGeneratorService.generateInvoicePdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "Invoice-Order-" + id + ".pdf");

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    // Endpoint Manual Trigger Kirim WhatsApp Dispatch (Mendukung Petugas 1 & 2)
    @PostMapping("/{id}/send-dispatch-whatsapp")
    public ResponseEntity<?> sendDispatchWhatsApp(@PathVariable Long id) {
        OrderSewa order = orderSewaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order sewa tidak ditemukan"));

        if (order.getPetugas1() == null && order.getPetugas2() == null) {
            return ResponseEntity.badRequest().body("Gagal: Belum ada petugas lapangan yang ditentukan pada order ini!");
        }

        boolean sentP1 = false;
        boolean sentP2 = false;

        String alamatTujuan = order.getAlamatAcara() != null ? order.getAlamatAcara() : "-";
        String namaPelanggan = order.getPelanggan() != null ? order.getPelanggan().getNamaPelanggan() :
                (order.getVendor() != null ? order.getVendor().getNamaVendor() : "-");
        String telpPelanggan = order.getPelanggan() != null ? order.getPelanggan().getKontak() :
                (order.getVendor() != null ? order.getVendor().getKontak() : "-");

        String frontendBaseUrl = "http://localhost:5173";
        String linkUploadBukti = frontendBaseUrl + "/order/" + order.getId() + "/upload-bukti";

        if (order.getPetugas1() != null && order.getPetugas1().getKontak() != null) {
            String pesanP1 = buildPesanWhatsApp(order.getPetugas1().getNamaLengkap(), order.getId(), namaPelanggan, telpPelanggan, alamatTujuan, linkUploadBukti);
            sentP1 = whatsAppService.sendTextMessage(order.getPetugas1().getKontak(), pesanP1);
        }

        if (order.getPetugas2() != null && order.getPetugas2().getKontak() != null) {
            String pesanP2 = buildPesanWhatsApp(order.getPetugas2().getNamaLengkap(), order.getId(), namaPelanggan, telpPelanggan, alamatTujuan, linkUploadBukti);
            sentP2 = whatsAppService.sendTextMessage(order.getPetugas2().getKontak(), pesanP2);
        }

        if (sentP1 || sentP2) {
            return ResponseEntity.ok("Notifikasi WhatsApp berhasil dikirim ke petugas lapangan!");
        } else {
            return ResponseEntity.status(500).body("Gagal mengirim pesan melalui WhatsApp Gateway.");
        }
    }

    // 🛠️ Helper Method untuk menyusun teks pesan WhatsApp
    private String buildPesanWhatsApp(String namaPetugas, Long orderId, String namaPelanggan, String telpPelanggan, String alamatTujuan, String linkUploadBukti) {
        return "🚨 *SURAT PERINTAH TUGAS LAPANGAN* 🚨\n\n" +
                "Halo *_" + namaPetugas + "_*,\n" +
                "Anda memiliki tugas pengantaran alat untuk order berikut:\n\n" +
                "📌 *No. Order:* #" + orderId + "\n" +
                "👤 *Pemesan:* " + namaPelanggan + " (" + telpPelanggan + ")\n" +
                "📍 *Alamat Acara:* " + alamatTujuan + "\n\n" +
                "📂 *Upload Bukti Lapangan & Surat Jalan:* \n" + linkUploadBukti + "\n\n" +
                "Harap selesaikan tugas sesuai SOP perusahaan. Terima kasih!";
    }

    // Endpoint untuk mengunduh PDF Surat Jalan
    @GetMapping("/{id}/download-surat-jalan")
    public ResponseEntity<byte[]> downloadSuratJalanPdf(@PathVariable Long id) {
        try {
            byte[] pdfBytes = pdfGeneratorService.generateSuratJalanPdf(id);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "surat-jalan-" + id + ".pdf");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // Endpoint untuk mengubah status order
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatusOrder(
            @PathVariable Long id,
            @RequestParam StatusOrder status
    ) {
        try {
            OrderSewa updated = orderSewaService.updateStatusOrder(id, status);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/status-invoice")
    public ResponseEntity<?> updateStatusInvoice(
            @PathVariable Long id,
            @RequestParam com.lmb.backend.enums.StatusInvoice statusInvoice
    ) {
        try {
            OrderSewa order = orderSewaRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Order sewa tidak ditemukan"));

            order.setStatusInvoice(statusInvoice);
            OrderSewa updated = orderSewaRepository.save(order);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}