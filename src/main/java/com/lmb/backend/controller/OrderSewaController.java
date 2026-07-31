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

    @GetMapping
    public ResponseEntity<List<OrderSewaResponseDTO>> getAllOrders() {
        // Pastikan variabel penampungnya menggunakan OrderSewaResponseDTO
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

    // Endpoint Assign 2 Petugas (Hanya Owner)
    @PostMapping("/{id}/assign")
    public ResponseEntity<?> assignPetugas(
            @PathVariable Long id,
            @RequestParam Long ownerId,
            @RequestParam Long petugas1Id,
            @RequestParam Long petugas2Id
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

    @Autowired
    private PdfGeneratorService pdfGeneratorService;

    @GetMapping("/{id}/download-invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long id) {
        byte[] pdfBytes = pdfGeneratorService.generateInvoicePdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "Invoice-Order-" + id + ".pdf");

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    @Autowired
    private WhatsAppService whatsAppService;
    @PostMapping("/{id}/send-dispatch-whatsapp")
    public ResponseEntity<?> sendDispatchWhatsApp(@PathVariable Long id) {
        OrderSewa order = orderSewaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order sewa tidak ditemukan"));

        // Pastikan ada petugas lapangan yang ditugaskan
        if (order.getPetugas1() == null) {
            return ResponseEntity.badRequest().body("Gagal: Petugas lapangan (Petugas 1) belum ditentukan pada order ini!");
        }

        String petugasPhone = order.getPetugas1().getKontak(); // Sesuaikan dengan getter nomor telepon di User.java
        String namaPetugas = order.getPetugas1().getNamaLengkap();

        if (petugasPhone == null || petugasPhone.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Gagal: Nomor telepon petugas lapangan tidak tersedia!");
        }

        // Ambil data alamat dari pelanggan
        String namaPelanggan = order.getPelanggan() != null ? order.getPelanggan().getNamaPelanggan() : "-";
        String alamatTujuan = order.getPelanggan() != null ? order.getPelanggan().getAlamat() : "-";
        String telpPelanggan = order.getPelanggan() != null ? order.getPelanggan().getKontak() : "-";

        // Definisikan Base URL Frontend / Aplikasi Lapangan Anda (bisa diatur via application.properties)
        String frontendBaseUrl = "https://app.lmb.com/lapangan";

        // Tautan aksi cepat untuk petugas
        String linkUbahStatus = frontendBaseUrl + "/order/" + order.getId() + "/ubah-status";
        String linkFotoBukti = frontendBaseUrl + "/order/" + order.getId() + "/upload-bukti";
        String linkSuratJalan = frontendBaseUrl + "/order/" + order.getId() + "/surat-jalan";

        // Format Pesan Surat Perintah Pengantaran
        String message = "🚨 *SURAT PERINTAH PENGANTARAN* 🚨\n\n" +
                "Halo *_" + namaPetugas + "_*,\n" +
                "Anda memiliki tugas pengantaran alat untuk order berikut:\n\n" +
                "📌 *No. Order:* #" + order.getId() + "\n" +
                "👤 *Pemesan:* " + namaPelanggan + " (" + telpPelanggan + ")\n" +
                "📍 *Alamat Tujuan:* " + alamatTujuan + "\n" +
                "*(Silakan gunakan titik sharelok yang dikirimkan terpisah oleh pelanggan ke WhatsApp)*\n\n" +
                "🛠️ *AKSI OPERASIONAL LAPANGAN:*\n" +
                "1️⃣ Ubah Status jadi Terkirim:\n" + linkUbahStatus + "\n\n" +
                "2️⃣ Upload Foto Bukti Pengiriman:\n" + linkFotoBukti + "\n\n" +
                "3️⃣ Lihat / Cetak Surat Jalan:\n" + linkSuratJalan + "\n\n" +
                "Harap selesaikan tugas sesuai SOP perusahaan. Terima kasih!";

        boolean isSent = whatsAppService.sendTextMessage(petugasPhone, message);

        if (isSent) {
            return ResponseEntity.ok("Surat Perintah Pengantaran berhasil dikirim ke WhatsApp Petugas: " + namaPetugas);
        } else {
            return ResponseEntity.status(500).body("Gagal mengirim pesan melalui WhatsApp Gateway.");
        }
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

    // Endpoint untuk mengubah status order (misal: KONFIRMASI, PENGAMBILAN, SELESAI, dll)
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


}