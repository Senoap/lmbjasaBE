package com.lmb.backend.service;

import com.lmb.backend.dto.InvoiceResponseDTO;
import com.lmb.backend.dto.OrderSewaResponseDTO;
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

    // 1. Ambil List Invoice (Order SELESAI masuk ke tbl_invoice, noInvoice & jatuhTempo KONDISI NULL)
    @Transactional
    public List<InvoiceResponseDTO> getAllInvoices() {
        List<OrderSewa> finishedOrders = orderSewaRepository.findByStatusOrderWithDetails(StatusOrder.SELESAI);

        for (OrderSewa order : finishedOrders) {
            boolean exists = invoiceRepository.findByOrderSewaId(order.getId()).isPresent();
            if (!exists) {
                Invoice invoice = new Invoice();
                invoice.setOrderSewa(order);
                invoice.setNoInvoice(null);
                invoice.setJatuhTempo(null); // 👈 Kondisi awal null
                invoice.setStatusInvoice(StatusInvoice.UNPAID);
                invoice.setTotalTagihan(order.getTotalNominal());

                invoiceRepository.save(invoice);
            }
        }

        List<Invoice> invoices = invoiceRepository.findAll();
        return invoices.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    // 2. Update Status & Generate Nomor Invoice (Divalidasi: Jatuh tempo tidak boleh null)
    @Transactional
    public InvoiceResponseDTO updateStatusAndGenerateInvoice(Long id, StatusInvoice newStatus) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice tidak ditemukan"));

        // 🛑 ATURAN: Tidak bisa mengubah status jika jatuh tempo belum di-set
        if (invoice.getJatuhTempo() == null) {
            throw new RuntimeException("Jatuh tempo belum diatur! Harap set jatuh tempo terlebih dahulu.");
        }

        StatusInvoice currentStatus = invoice.getStatusInvoice();

        if (!validateStatusTransition(currentStatus, newStatus)) {
            throw new RuntimeException("Perubahan status dari " + currentStatus + " ke " + newStatus + " tidak diizinkan.");
        }

        if (newStatus == StatusInvoice.PROCESSINGPAID && (invoice.getNoInvoice() == null || invoice.getNoInvoice().isEmpty())) {
            String generatedNo = generateInvoiceNumber(invoice.getId());
            invoice.setNoInvoice(generatedNo);
        }

        invoice.setStatusInvoice(newStatus);
        Invoice updated = invoiceRepository.save(invoice);
        return convertToDTO(updated);
    }

    // 3. Update Jatuh Tempo Berdasarkan Jumlah Hari (Divalidasi: Hanya bisa di-set sekali)
    @Transactional
    public InvoiceResponseDTO updateJatuhTempo(Long id, Integer hari) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice tidak ditemukan"));

        // 🛑 ATURAN: Jika jatuh tempo sudah ada isinya, tolak perubahan (terkunci)
        if (invoice.getJatuhTempo() != null) {
            throw new RuntimeException("Jatuh tempo sudah diatur dan tidak dapat diubah lagi!");
        }

        // Ambil tanggal dasar dari tanggal invoice dibuat, jika null gunakan waktu sekarang
        LocalDateTime baseDate = invoice.getTanggalInvoice() != null
                ? invoice.getTanggalInvoice()
                : LocalDateTime.now();

        // Set tanggal jatuh tempo berdasarkan penambahan hari
        invoice.setJatuhTempo(baseDate.plusDays(hari));

        Invoice updated = invoiceRepository.save(invoice);
        return convertToDTO(updated);
    }

    // --- HELPER METHODS ---
    private InvoiceResponseDTO convertToDTO(Invoice invoice) {
        InvoiceResponseDTO dto = new InvoiceResponseDTO();
        dto.setId(invoice.getId());
        dto.setNoInvoice(invoice.getNoInvoice() != null ? invoice.getNoInvoice() : "Belum Tersedia");
        dto.setStatusInvoice(invoice.getStatusInvoice());

        if (invoice.getJatuhTempo() != null) {
            dto.setJatuhTempo(invoice.getJatuhTempo());
        }

        OrderSewa order = invoice.getOrderSewa();
        if (order != null) {
            dto.setOrderSewaId(order.getId());
            dto.setTanggalAcara(order.getTanggalAcara());

            dto.setTipePelanggan(order.getTipePemesan() != null ? order.getTipePemesan().name() : "-");
            dto.setAlamatAcara(order.getAlamatAcara());

            String namaPihak = "-";
            if (order.getPelanggan() != null && order.getPelanggan().getNamaPelanggan() != null) {
                namaPihak = order.getPelanggan().getNamaPelanggan();
            } else if (order.getVendor() != null && order.getVendor().getNamaVendor() != null) {
                namaPihak = order.getVendor().getNamaVendor();
            }
            dto.setNamaPelanggan(namaPihak);

            // 1. Buat objek utama OrderSewaResponseDTO
            OrderSewaResponseDTO orderDto = new OrderSewaResponseDTO();
            orderDto.setId(order.getId());
            orderDto.setCatatan(order.getCatatan());
            orderDto.setTotalNominal(order.getTotalNominal());

            // 2. Mapping list detail barang
            if (order.getOrderSewaDetails() != null) {
                List<OrderSewaResponseDTO.OrderSewaDetailResponseDTO> detailDtos = order.getOrderSewaDetails().stream().map(detail -> {
                    OrderSewaResponseDTO.OrderSewaDetailResponseDTO detailDto = new OrderSewaResponseDTO.OrderSewaDetailResponseDTO();

                    detailDto.setId(detail.getId());
                    detailDto.setJumlahSewa(detail.getJumlahSewa());

                    // Jika Barang tidak null, kita mapping ke DTO-nya (BarangInfo)
                    if (detail.getBarang() != null) {
                        // Sesuaikan dengan struktur DTO BarangInfo di dalam OrderSewaResponseDTO Anda:
                        OrderSewaResponseDTO.OrderSewaDetailResponseDTO.BarangInfo barangDto =
                                new OrderSewaResponseDTO.OrderSewaDetailResponseDTO.BarangInfo();

                        barangDto.setId(detail.getBarang().getId());
                        // Sesuaikan getter nama barang di entity Barang Anda (misal: getNamaBarang() atau getNama())
                        barangDto.setNamaBarang(detail.getBarang().getNamaBarang());

                        detailDto.setBarang(barangDto);
                    }

                    return detailDto;
                }).collect(Collectors.toList());

                orderDto.setOrderSewaDetails(detailDtos);
            }

            dto.setOrderSewa(orderDto);
        } else {
            dto.setOrderSewaId(null);
            dto.setTanggalAcara(null);
            dto.setNamaPelanggan("-");
            dto.setTipePelanggan(null);
            dto.setAlamatAcara(null);
            dto.setOrderSewa(null);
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