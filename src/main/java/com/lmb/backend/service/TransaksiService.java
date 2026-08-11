package com.lmb.backend.service;

import com.lmb.backend.dto.TransaksiRequest;
import com.lmb.backend.entity.Invoice;
import com.lmb.backend.entity.Transaksi;
import com.lmb.backend.repository.InvoiceRepository;
import com.lmb.backend.repository.TransaksiRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransaksiService {

    @Autowired
    private TransaksiRepository transaksiRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Transactional
    public Transaksi buatTransaksiOtomatis(TransaksiRequest request) {
        // 1. Cari Invoice berdasarkan ID
        Invoice invoice = invoiceRepository.findById(request.getInvoiceId())
                .orElseThrow(() -> new RuntimeException("Invoice dengan ID " + request.getInvoiceId() + " tidak ditemukan"));

        // 2. Mapping DTO ke Entity Transaksi
        Transaksi transaksi = new Transaksi();
        transaksi.setInvoice(invoice);
        transaksi.setJumlahBayar(request.getJumlahBayar());
        transaksi.setMetodePembayaran(request.getMetodePembayaran());

        // (Opsional) Jika ingin otomatis mengubah status invoice menjadi Lunas/Paid saat transaksi masuk:
        // invoice.setStatusInvoice(StatusInvoice.PAID);
        // invoiceRepository.save(invoice);

        // 3. Simpan ke Database
        return transaksiRepository.save(transaksi);
    }
}