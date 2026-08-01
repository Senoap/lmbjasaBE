package com.lmb.backend.service;

import com.lmb.backend.dto.InvoiceResponseDTO;
import com.lmb.backend.entity.Invoice;
import com.lmb.backend.entity.OrderSewa;
import com.lmb.backend.enums.StatusInvoice;
import com.lmb.backend.enums.StatusOrder;
import com.lmb.backend.repository.InvoiceRepository;
import com.lmb.backend.repository.OrderSewaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private OrderSewaRepository orderSewaRepository;

    // 1. Ambil List Invoice (Otomatis masukkan order SELESAI ke tbl_invoice jika belum ada, dengan noInvoice = null)
    @Transactional
    public List<InvoiceResponseDTO> getAllInvoices() {
        // Cari semua order yang statusnya SELESAI
        List<OrderSewa> finishedOrders = orderSewaRepository.findByStatusOrder(StatusOrder.SELESAI);

        for (OrderSewa order : finishedOrders) {
            // Cek apakah order ini sudah ada di tbl_invoice
            boolean exists = invoiceRepository.findByOrderSewaId(order.getId()).isPresent();
            if (!exists) {
                // Jika belum ada, otomatis simpan ke tbl_invoice TANPA nomor invoice (null)
                Invoice invoice = new Invoice();
                invoice.setOrderSewa(order);
                invoice.setNoInvoice(null); // Belum ada nomor invoice
                invoice.setStatusInvoice(StatusInvoice.UNPAID); // Status awal masuk
                invoice.setTotalTagihan(order.getTotalNominal());
                invoice.setJatuhTempo(LocalDateTime.now().plusDays(3));

                invoiceRepository.save(invoice);
            }
        }

        // Kembalikan semua data yang sudah ada di tbl_invoice
        List<Invoice> invoices = invoiceRepository.findAll();
        return invoices.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    // 2. Update Status & Generate Nomor Invoice saat menjadi PROCESSINGPAID
    @Transactional
    public InvoiceResponseDTO updateStatusAndGenerateInvoice(Long id, StatusInvoice newStatus) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice tidak ditemukan"));

        StatusInvoice currentStatus = invoice.getStatusInvoice();

        // Validasi transisi status
        if (!validateStatusTransition(currentStatus, newStatus)) {
            throw new RuntimeException("Perubahan status dari " + currentStatus + " ke " + newStatus + " tidak diizinkan.");
        }

        // Jika status diubah menjadi PROCESSINGPAID dan noInvoice masih kosong/null
        if (newStatus == StatusInvoice.PROCESSINGPAID && (invoice.getNoInvoice() == null || invoice.getNoInvoice().isEmpty())) {
            String generatedNo = generateInvoiceNumber(invoice.getId());
            invoice.setNoInvoice(generatedNo);
        }

        invoice.setStatusInvoice(newStatus);
        Invoice updated = invoiceRepository.save(invoice);
        return convertToDTO(updated);
    }

    // 3. Update Jatuh Tempo
    @Transactional
    public InvoiceResponseDTO updateJatuhTempo(Long id, Integer hari) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice tidak ditemukan"));

        invoice.setJatuhTempo(LocalDateTime.now().plusDays(hari));
        Invoice updated = invoiceRepository.save(invoice);
        return convertToDTO(updated);
    }

    // --- HELPER METHODS ---

    private InvoiceResponseDTO convertToDTO(Invoice invoice) {
        InvoiceResponseDTO dto = new InvoiceResponseDTO();
        dto.setId(invoice.getId());
        dto.setNoInvoice(invoice.getNoInvoice() != null ? invoice.getNoInvoice() : "Belum Tersedia");

        OrderSewa order = invoice.getOrderSewa();
        if (order != null) {
            dto.setOrderSewaId(order.getId());
            dto.setTanggalAcara(order.getTanggalAcara()); // 👈 Ambil tanggal acara dari order sewa

            // Cek apakah pemesan dari Pelanggan atau Vendor (Partner)
            String namaPihak = "-";
            if (order.getPelanggan() != null && order.getPelanggan().getNamaPelanggan() != null) {
                namaPihak = order.getPelanggan().getNamaPelanggan();
            } else if (order.getVendor() != null && order.getVendor().getNamaVendor() != null) {
                namaPihak = order.getVendor().getNamaVendor();
            }
            dto.setNamaPelanggan(namaPihak);
        } else {
            dto.setOrderSewaId(null);
            dto.setTanggalAcara(null);
            dto.setNamaPelanggan("-");
        }

        dto.setTotalTagihan(invoice.getTotalTagihan());
        dto.setStatus(invoice.getStatusInvoice().name());
        dto.setTanggalDibuat(invoice.getTanggalInvoice());

        return dto;
    }

    private String generateInvoiceNumber(Long id) {
        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        int year = now.getYear();
        String romanMonth = convertToRoman(month);
        return String.format("INV-%03d/%s/%d", id, romanMonth, year);
    }

    private String convertToRoman(int month) {
        String[] romans = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII"};
        return (month >= 1 && month <= 12) ? romans[month - 1] : "I";
    }

    private boolean validateStatusTransition(StatusInvoice current, StatusInvoice target) {
        if (current == StatusInvoice.UNPAID && target == StatusInvoice.PROCESSINGPAID) return true;
        if (current == StatusInvoice.PROCESSINGPAID && target == StatusInvoice.PAID) return true;
        if (current == StatusInvoice.OVERDUE && target == StatusInvoice.PAID) return true;
        return false;
    }
}