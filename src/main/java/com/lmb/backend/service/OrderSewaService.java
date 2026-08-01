package com.lmb.backend.service;

import com.lmb.backend.dto.OrderSewaDetailResponseDTO;
import com.lmb.backend.dto.OrderSewaRequest;
import com.lmb.backend.dto.OrderSewaResponseDTO;
import com.lmb.backend.entity.*;
import com.lmb.backend.enums.StatusInvoice;
import com.lmb.backend.enums.StatusOrder;
import com.lmb.backend.enums.TipePelanggan;
import com.lmb.backend.enums.TipePemesan;
import com.lmb.backend.repository.*;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderSewaService {

    @Autowired
    private OrderSewaRepository orderSewaRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PelangganRepository pelangganRepository;

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private OrderSewaDetailRepository orderSewaDetailRepository;

    @Autowired
    private BarangRepository barangRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private WhatsAppService whatsAppService;

    @Transactional(readOnly = true)
    public List<OrderSewaResponseDTO> getAllOrders() {
        List<OrderSewa> orders = orderSewaRepository.findAll();

        return orders.stream().map(order -> {
            OrderSewaResponseDTO dto = new OrderSewaResponseDTO();
            dto.setId(order.getId());
            dto.setNomorOrder("ORD-" + order.getId());
            dto.setTanggalSewa(order.getTanggalOrder());
            dto.setTanggalAcara(order.getTanggalAcara());
            dto.setTanggalOrder(order.getTanggalOrder());
            dto.setAlamatAcara(order.getAlamatAcara());
            dto.setPic(order.getPic());
            dto.setCatatan(order.getCatatan());
            dto.setLamaSewa(order.getLamaSewa());
            dto.setTotalNominal(order.getTotalNominal());
            dto.setStatusOrder(order.getStatusOrder() != null ? order.getStatusOrder().name() : null);

            dto.setNomorInvoice(generateNomorInvoice(order));
            // Tentukan tipe pelanggan
            boolean isPerorangan = order.getPelanggan() != null;
            dto.setTipePelanggan(isPerorangan ? com.lmb.backend.enums.TipePelanggan.PERORANGAN : com.lmb.backend.enums.TipePelanggan.EVENT_ORGANIZER);

            // Mapping Pelanggan & ID-nya
            if (order.getPelanggan() != null) {
                dto.setPelangganId(order.getPelanggan().getId());
                OrderSewaResponseDTO.PelangganInfo pInfo = new OrderSewaResponseDTO.PelangganInfo();
                pInfo.setId(order.getPelanggan().getId());
                pInfo.setNamaPelanggan(order.getPelanggan().getNamaPelanggan());
                pInfo.setKontak(order.getPelanggan().getKontak());
                pInfo.setAlamat(order.getPelanggan().getAlamat());
                dto.setPelanggan(pInfo);
            }

            // Mapping Vendor & ID-nya
            if (order.getVendor() != null) {
                dto.setVendorId(order.getVendor().getId());
                OrderSewaResponseDTO.VendorInfo vInfo = new OrderSewaResponseDTO.VendorInfo();
                vInfo.setId(order.getVendor().getId());
                vInfo.setNamaVendor(order.getVendor().getNamaVendor());
                vInfo.setKontak(order.getVendor().getKontak());
                vInfo.setAlamat(order.getVendor().getAlamat());
                dto.setVendor(vInfo);
            }

            // 👈 MAPPING PETUGAS 1 (Lengkap dengan kurung kurawalnya)
            if (order.getPetugas1() != null) {
                OrderSewaResponseDTO.UserInfo p1Info = new OrderSewaResponseDTO.UserInfo();
                p1Info.setId(order.getPetugas1().getId());
                p1Info.setNamaLengkap(order.getPetugas1().getNamaLengkap());
                p1Info.setUsername(order.getPetugas1().getUsername());
                dto.setPetugas1(p1Info);
            }

            // 👈 MAPPING PETUGAS 2 (Ditambahkan agar ikut ter-mapping)
            if (order.getPetugas2() != null) {
                OrderSewaResponseDTO.UserInfo p2Info = new OrderSewaResponseDTO.UserInfo();
                p2Info.setId(order.getPetugas2().getId());
                p2Info.setNamaLengkap(order.getPetugas2().getNamaLengkap());
                p2Info.setUsername(order.getPetugas2().getUsername());
                dto.setPetugas2(p2Info);
            }

            // Mapping Details & barangId
            List<OrderSewaDetail> details = orderSewaDetailRepository.findByOrderSewaId(order.getId());
            if (details != null && !details.isEmpty()) {
                List<OrderSewaResponseDTO.OrderSewaDetailResponseDTO> detailDTOs = details.stream().map(detail -> {
                    OrderSewaResponseDTO.OrderSewaDetailResponseDTO detailDTO = new OrderSewaResponseDTO.OrderSewaDetailResponseDTO();
                    detailDTO.setId(detail.getId());
                    detailDTO.setJumlahSewa(detail.getJumlahSewa());

                    if (detail.getBarang() != null) {
                        detailDTO.setBarangId(detail.getBarang().getId());
                        OrderSewaResponseDTO.OrderSewaDetailResponseDTO.BarangInfo bInfo = new OrderSewaResponseDTO.OrderSewaDetailResponseDTO.BarangInfo();
                        bInfo.setId(detail.getBarang().getId());
                        bInfo.setNamaBarang(detail.getBarang().getNamaBarang());
                        detailDTO.setBarang(bInfo);
                    }

                    return detailDTO;
                }).collect(Collectors.toList());

                dto.setOrderSewaDetails(detailDTOs);
            }

            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public OrderSewa createOrder(OrderSewaRequest request) {
        OrderSewa order = new OrderSewa();

        // 1. Tentukan tipe pemesan & relasi (Pelanggan / Vendor)
        if (request.getTipePelanggan() == TipePelanggan.PERORANGAN) {
            order.setTipePemesan(TipePemesan.PELANGGAN);

            if ("BARU".equals(request.getStatusData())) {
                Pelanggan pelangganBaru = new Pelanggan();
                pelangganBaru.setNamaPelanggan(request.getNamaBaru());
                pelangganBaru.setKontak(request.getKontakBaru());
                pelangganBaru.setAlamat(request.getAlamatBaru());
                pelangganBaru.setTipePelanggan(TipePelanggan.PERORANGAN);
                order.setPelanggan(pelangganRepository.save(pelangganBaru));
            } else {
                Pelanggan pelanggan = pelangganRepository.findById(request.getPelangganId())
                        .orElseThrow(() -> new RuntimeException("Pelanggan tidak ditemukan"));
                order.setPelanggan(pelanggan);
            }
            order.setVendor(null);

        } else if (request.getTipePelanggan() == TipePelanggan.EVENT_ORGANIZER) {
            order.setTipePemesan(TipePemesan.VENDOR);

            if ("BARU".equals(request.getStatusData())) {
                Vendor vendorBaru = new Vendor();
                vendorBaru.setNamaVendor(request.getNamaBaru());
                vendorBaru.setKontak(request.getKontakBaru());
                vendorBaru.setAlamat(request.getAlamatBaru());
                order.setVendor(vendorRepository.save(vendorBaru));
            } else {
                Vendor vendor = vendorRepository.findById(request.getVendorId())
                        .orElseThrow(() -> new RuntimeException("Vendor tidak ditemukan"));
                order.setVendor(vendor);
            }
            order.setPelanggan(null);
        }

        // 2. Tentukan Lama Sewa (Ambil dari request, atau hitung otomatis jika kosong)
        Integer lamaSewa = request.getLamaSewa();
        if (lamaSewa == null || lamaSewa <= 0) {
            long hari = ChronoUnit.DAYS.between(request.getTanggalOrder(), request.getTanggalAcara());
            lamaSewa = (int) (hari <= 0 ? 1 : hari);
        }
        BigDecimal durasiHari = BigDecimal.valueOf(lamaSewa);

        order.setPic(request.getPic());
        order.setTanggalOrder(request.getTanggalOrder());
        order.setTanggalAcara(request.getTanggalAcara());
        order.setAlamatAcara(request.getAlamatAcara());
        order.setLamaSewa(lamaSewa);
        order.setCatatan(request.getCatatan());
        order.setStatusOrder(StatusOrder.BARU);

        // ==========================================================
        // 3. HITUNG TOTAL NOMINAL BERDASARKAN LAMA SEWA
        // ==========================================================
        BigDecimal totalKeseluruhan = BigDecimal.ZERO;

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (var itemReq : request.getItems()) {
                Barang barang = barangRepository.findById(itemReq.getBarangId())
                        .orElseThrow(() -> new RuntimeException("Barang dengan ID " + itemReq.getBarangId() + " tidak ditemukan"));

                BigDecimal hargaSatuan = barang.getHargaSewaPerHari();
                BigDecimal jumlah = BigDecimal.valueOf(itemReq.getJumlahSewa());

                BigDecimal subtotal = hargaSatuan.multiply(jumlah).multiply(durasiHari);
                totalKeseluruhan = totalKeseluruhan.add(subtotal);
            }
        }

        order.setTotalNominal(request.getTotalNominal() != null ? request.getTotalNominal() : totalKeseluruhan);

        // 4. Simpan header order
        OrderSewa savedOrder = orderSewaRepository.save(order);

        // 5. Simpan detail item barang sewa
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (var itemReq : request.getItems()) {
                Barang barang = barangRepository.findById(itemReq.getBarangId()).get();
                BigDecimal hargaSatuan = barang.getHargaSewaPerHari();
                BigDecimal jumlah = BigDecimal.valueOf(itemReq.getJumlahSewa());
                BigDecimal subtotal = hargaSatuan.multiply(jumlah).multiply(durasiHari);

                OrderSewaDetail detail = new OrderSewaDetail();
                detail.setOrderSewa(savedOrder);
                detail.setBarang(barang);
                detail.setJumlahSewa(itemReq.getJumlahSewa());
                detail.setHargaSatuan(hargaSatuan);
                detail.setSubtotal(subtotal);

                orderSewaDetailRepository.save(detail);
            }
        }

        return savedOrder;
    }

    // ==========================================
    // UPDATE ORDER SEWA
    // ==========================================
    @Transactional
    public OrderSewa updateOrder(Long id, OrderSewaRequest request) {
        OrderSewa order = orderSewaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order sewa dengan ID " + id + " tidak ditemukan"));

        if (request.getTipePelanggan() == TipePelanggan.PERORANGAN) {
            order.setTipePemesan(TipePemesan.PELANGGAN);

            if ("BARU".equals(request.getStatusData())) {
                Pelanggan pelangganBaru = new Pelanggan();
                pelangganBaru.setNamaPelanggan(request.getNamaBaru());
                pelangganBaru.setKontak(request.getKontakBaru());
                pelangganBaru.setAlamat(request.getAlamatBaru());
                pelangganBaru.setTipePelanggan(TipePelanggan.PERORANGAN);
                order.setPelanggan(pelangganRepository.save(pelangganBaru));
            } else {
                Pelanggan pelanggan = pelangganRepository.findById(request.getPelangganId())
                        .orElseThrow(() -> new RuntimeException("Pelanggan tidak ditemukan"));
                order.setPelanggan(pelanggan);
            }
            order.setVendor(null);

        } else if (request.getTipePelanggan() == TipePelanggan.EVENT_ORGANIZER) {
            order.setTipePemesan(TipePemesan.VENDOR);

            if ("BARU".equals(request.getStatusData())) {
                Vendor vendorBaru = new Vendor();
                vendorBaru.setNamaVendor(request.getNamaBaru());
                vendorBaru.setKontak(request.getKontakBaru());
                vendorBaru.setAlamat(request.getAlamatBaru());
                order.setVendor(vendorRepository.save(vendorBaru));
            } else {
                Vendor vendor = vendorRepository.findById(request.getVendorId())
                        .orElseThrow(() -> new RuntimeException("Vendor tidak ditemukan"));
                order.setVendor(vendor);
            }
            order.setPelanggan(null);
        }

        Integer lamaSewa = request.getLamaSewa();
        if (lamaSewa == null || lamaSewa <= 0) {
            long hari = ChronoUnit.DAYS.between(request.getTanggalOrder(), request.getTanggalAcara());
            lamaSewa = (int) (hari <= 0 ? 1 : hari);
        }
        BigDecimal durasiHari = BigDecimal.valueOf(lamaSewa);

        order.setPic(request.getPic());
        order.setTanggalOrder(request.getTanggalOrder());
        order.setTanggalAcara(request.getTanggalAcara());
        order.setAlamatAcara(request.getAlamatAcara());
        order.setLamaSewa(lamaSewa);
        order.setCatatan(request.getCatatan());

        // Hapus detail lama
        orderSewaDetailRepository.deleteByOrderSewaId(id);

        BigDecimal totalKeseluruhan = BigDecimal.ZERO;

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (var itemReq : request.getItems()) {
                Barang barang = barangRepository.findById(itemReq.getBarangId())
                        .orElseThrow(() -> new RuntimeException("Barang dengan ID " + itemReq.getBarangId() + " tidak ditemukan"));

                BigDecimal hargaSatuan = barang.getHargaSewaPerHari();
                BigDecimal jumlah = BigDecimal.valueOf(itemReq.getJumlahSewa());

                BigDecimal subtotal = hargaSatuan.multiply(jumlah).multiply(durasiHari);
                totalKeseluruhan = totalKeseluruhan.add(subtotal);

                OrderSewaDetail detail = new OrderSewaDetail();
                detail.setOrderSewa(order);
                detail.setBarang(barang);
                detail.setJumlahSewa(itemReq.getJumlahSewa());
                detail.setHargaSatuan(hargaSatuan);
                detail.setSubtotal(subtotal);

                orderSewaDetailRepository.save(detail);
            }
        }

        order.setTotalNominal(request.getTotalNominal() != null ? request.getTotalNominal() : totalKeseluruhan);
        return orderSewaRepository.save(order);
    }

    @Transactional
    public void deleteOrder(Long id) {
        OrderSewa order = orderSewaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order sewa dengan ID " + id + " tidak ditemukan"));
        orderSewaDetailRepository.deleteByOrderSewaId(id);
        orderSewaRepository.delete(order);
    }

    @Transactional
    public OrderSewa assignPetugas(Long orderId, Long ownerId, Long petugas1Id, Long petugas2Id) {
        OrderSewa order = orderSewaRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order sewa tidak ditemukan"));

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner tidak ditemukan"));

        User petugas1 = userRepository.findById(petugas1Id)
                .orElseThrow(() -> new RuntimeException("Petugas 1 tidak ditemukan"));

        // Petugas 2 dibuat opsional (bisa null)
        User petugas2 = null;
        if (petugas2Id != null) {
            petugas2 = userRepository.findById(petugas2Id)
                    .orElseThrow(() -> new RuntimeException("Petugas 2 tidak ditemukan"));
        }

        order.setPetugas1(petugas1);
        order.setPetugas2(petugas2);
        order.setAssignedAt(LocalDateTime.now());
        order.setAssignedBy(owner);

        OrderSewa savedOrder = orderSewaRepository.save(order);

        // 🚀 KIRIM OTOMATIS WHATSAPP KE PETUGAS 1 & 2 (TANPA TOTAL BIAYA)
        kirimNotifikasiAssignmentKePetugas(petugas1, savedOrder);
        if (petugas2 != null) {
            kirimNotifikasiAssignmentKePetugas(petugas2, savedOrder);
        }

        return savedOrder;
    }

    // Helper private untuk format pesan WhatsApp penugasan lapangan + Link Upload
    private void kirimNotifikasiAssignmentKePetugas(User petugas, OrderSewa order) {
        if (petugas.getKontak() == null || petugas.getKontak().trim().isEmpty()) {
            return; // Lewati jika nomor kontak kosong
        }

        String namaPelanggan = "-";
        String telpPelanggan = "-";
        String alamatTujuan = order.getAlamatAcara() != null ? order.getAlamatAcara() : "-";

        if (order.getPelanggan() != null) {
            namaPelanggan = order.getPelanggan().getNamaPelanggan();
            telpPelanggan = order.getPelanggan().getKontak();
        } else if (order.getVendor() != null) {
            namaPelanggan = order.getVendor().getNamaVendor();
            telpPelanggan = order.getVendor().getKontak();
        }

        String tglAcara = order.getTanggalAcara() != null ? order.getTanggalAcara().toString() : "-";
        int lamaSewa = order.getLamaSewa() != null ? order.getLamaSewa() : 1;
        String pic = order.getPic() != null ? order.getPic() : "-";

        // 🔗 Tautan Akses Lapangan (Sesuaikan URL domain frontend Anda)
        String frontendBaseUrl = "http://localhost:5173";
        String linkUploadBuktiBarang = frontendBaseUrl + "/order/" + order.getId() + "/upload-bukti";
        String linkUploadSuratJalan = frontendBaseUrl + "/order/" + order.getId() + "/upload-surat-jalan";

        // Format Pesan WhatsApp (BERSIH DARI TOTAL BIAYA + ADA LINK UPLOAD)
        String pesan = "🚨 *SURAT PERINTAH TUGAS LAPANGAN* 🚨\n\n" +
                "Halo *_" + petugas.getNamaLengkap() + "_*,\n" +
                "Anda telah ditugaskan untuk pengantaran/pengelolaan order berikut:\n\n" +
                "📌 *No. Order:* #" + order.getId() + "\n" +
                "👤 *Pemesan:* " + namaPelanggan + " (" + telpPelanggan + ")\n" +
                "👤 *PIC Lokasi:* " + pic + "\n" +
                "📅 *Tgl Acara:* " + tglAcara + " (" + lamaSewa + " Hari)\n" +
                "📍 *Alamat Acara:* " + alamatTujuan + "\n\n" +
                "📂 *AKSI LAPANGAN & UPLOAD BUKTI:*\n" +
                "1️⃣ Upload Foto Bukti Pengiriman:\n" + linkUploadBuktiBarang + "\n\n" +
                "2️⃣ Upload Surat Jalan (Tanda Tangan):\n" + linkUploadSuratJalan + "\n\n" +
                "Mohon jalankan tugas sesuai SOP perusahaan. Terima kasih!";

        try {
            whatsAppService.sendTextMessage(petugas.getKontak(), pesan);
        } catch (Exception e) {
            System.err.println("Gagal mengirim WhatsApp ke petugas " + petugas.getUsername() + ": " + e.getMessage());
        }
    }

    @Transactional
    public OrderSewa updateTerkirim(Long orderId, MultipartFile fotoBarang, MultipartFile fotoSuratJalan) {
        OrderSewa order = orderSewaRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order sewa tidak ditemukan"));

        try {
            String namaFileBarang = System.currentTimeMillis() + "_" + fotoBarang.getOriginalFilename();
            String namaFileSuratJalan = System.currentTimeMillis() + "_" + fotoSuratJalan.getOriginalFilename();

            order.setFotoBarangDiturunkan(namaFileBarang);
            order.setFotoSuratJalan(namaFileSuratJalan);
            order.setStatusOrder(StatusOrder.TERKIRIM);
            order.setWaktuTerkirim(LocalDateTime.now());
        } catch (Exception e) {
            throw new RuntimeException("Gagal mengunggah foto bukti: " + e.getMessage());
        }

        return orderSewaRepository.save(order);
    }

    // ==========================================
    // UPDATE STATUS ORDER (DENGAN VALIDASI & AUTO INVOICE)
    // ==========================================
    @Transactional
    public OrderSewa updateStatusOrder(Long id, StatusOrder statusBaru) {
        OrderSewa order = orderSewaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order sewa dengan ID " + id + " tidak ditemukan"));

        StatusOrder statusLama = order.getStatusOrder();

        // 🛡️ Validasi Alur Status (State Machine)
        if (statusLama == StatusOrder.DIBATALKAN || statusLama == StatusOrder.SELESAI) {
            throw new RuntimeException("Order yang sudah " + statusLama + " tidak dapat diubah statusnya lagi.");
        }

        if (statusLama == StatusOrder.BARU && statusBaru != StatusOrder.KONFIRMASI) {
            throw new RuntimeException("Status BARU hanya bisa diubah ke KONFIRMASI.");
        }
        if (statusLama == StatusOrder.KONFIRMASI && statusBaru != StatusOrder.DIKIRIM && statusBaru != StatusOrder.DIBATALKAN) {
            throw new RuntimeException("Status KONFIRMASI hanya bisa diubah ke DIKIRIM atau DIBATALKAN.");
        }
        if (statusLama == StatusOrder.DIKIRIM && statusBaru != StatusOrder.TERKIRIM) {
            throw new RuntimeException("Status DIKIRIM hanya bisa diubah ke TERKIRIM.");
        }
        if (statusLama == StatusOrder.TERKIRIM && statusBaru != StatusOrder.PENGAMBILAN) {
            throw new RuntimeException("Status TERKIRIM hanya bisa diubah ke PENGAMBILAN.");
        }
        if (statusLama == StatusOrder.PENGAMBILAN && statusBaru != StatusOrder.SELESAI) {
            throw new RuntimeException("Status PENGAMBILAN hanya bisa diubah ke SELESAI.");
        }

        order.setStatusOrder(statusBaru);
        OrderSewa savedOrder = orderSewaRepository.save(order);

        // 🚀 Jika status berubah menjadi SELESAI, buat Invoice secara otomatis
        if (statusBaru == StatusOrder.SELESAI) {
            buatInvoiceOtomatis(savedOrder);
        }

        return savedOrder;
    }

    // 🚀 Update method buatInvoiceOtomatis agar aman jika request bernilai null
    private void buatInvoiceOtomatis(OrderSewa order) {
        buatInvoiceOtomatis(order, null);
    }

    private void buatInvoiceOtomatis(OrderSewa order, OrderSewaRequest request) {
        boolean invoiceSudahAda = invoiceRepository.existsByOrderSewaId(order.getId());
        if (!invoiceSudahAda) {
            Invoice invoice = new Invoice();
            invoice.setOrderSewa(order);
            invoice.setNoInvoice(null);
            invoice.setTotalTagihan(order.getTotalNominal());
            invoice.setStatusInvoice(StatusInvoice.UNPAID);
            invoice.setTanggalInvoice(LocalDateTime.now());

            // Tentukan jumlah hari jatuh tempo (Ambil dari request, jika null pakai default 3 hari)
            int hariJatuhTempo = (request != null && request.getJatuhTempoHari() != null && request.getJatuhTempoHari() > 0)
                    ? request.getJatuhTempoHari()
                    : 3;

            invoice.setJatuhTempo(LocalDateTime.now().plusDays(hariJatuhTempo));

            invoiceRepository.save(invoice);
        }
    }

    // 🛠️ Helper Backend: Menghasilkan Format Nomor Invoice (Contoh: INV-001/VII/3126)
    public String generateNomorInvoice(OrderSewa order) {
        if (order == null || order.getId() == null) return "-";

        // 1. 3 digit nomor order (padding 0 di depan)
        String paddedId = String.format("%03d", order.getId());

        // 2. Ambil tanggal acuan (prioritas waktu terkirim, jika kosong pakai tanggal order)
        java.time.LocalDate date = order.getWaktuTerkirim() != null
                ? order.getWaktuTerkirim().toLocalDate()
                : (order.getTanggalOrder() != null ? order.getTanggalOrder() : java.time.LocalDate.now());

        // 3. Konversi bulan ke Romawi
        int monthValue = date.getMonthValue();
        String[] romanMonths = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII"};
        String romanMonth = (monthValue >= 1 && monthValue <= 12) ? romanMonths[monthValue] : "I";

        // 4. Format ddYY (Hari 2 digit + 2 digit tahun terakhir)
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("ddyy");
        String ddYY = date.format(dtf);

        return "INV-" + paddedId + "/" + romanMonth + "/" + ddYY;
    }
}