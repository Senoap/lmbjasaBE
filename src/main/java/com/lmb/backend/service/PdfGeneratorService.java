package com.lmb.backend.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lmb.backend.entity.CompanyProfile;
import com.lmb.backend.entity.OrderSewa;
import com.lmb.backend.repository.CompanyProfileRepository;
import com.lmb.backend.repository.OrderSewaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class PdfGeneratorService {

    @Autowired
    private OrderSewaRepository orderSewaRepository;

    @Autowired
    private CompanyProfileRepository companyProfileRepository;

    // Helper untuk mengambil profil perusahaan (ambil data pertama)
    private CompanyProfile getCompanyProfile() {
        return companyProfileRepository.findAll().stream().findFirst()
                .orElseGet(CompanyProfile::new);
    }

    // Helper reusable untuk Header PDF (Logo & Identitas Perusahaan)
    private void addHeaderCompanyInfo(Document document, CompanyProfile company) throws DocumentException {
        // Render Logo jika URL-nya tersedia
        if (company.getLogoUrl() != null && !company.getLogoUrl().isEmpty()) {
            try {
                Image logo = Image.getInstance(company.getLogoUrl());
                logo.scaleToFit(60, 60);
                logo.setAlignment(Element.ALIGN_CENTER);
                document.add(logo);
            } catch (Exception e) {
                // Abaikan jika gambar logo gagal dimuat/invalid URL
            }
        }

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

        Paragraph kompName = new Paragraph(company.getNamaPerusahaan() != null ? company.getNamaPerusahaan() : "RENTAL ALAT", titleFont);
        kompName.setAlignment(Element.ALIGN_CENTER);
        document.add(kompName);

        Paragraph kompAddress = new Paragraph(company.getAlamat() != null ? company.getAlamat() : "-", normalFont);
        kompAddress.setAlignment(Element.ALIGN_CENTER);
        document.add(kompAddress);

        Paragraph kompContact = new Paragraph("Telp: " + (company.getTelepon() != null ? company.getTelepon() : "-") + " | Email: " + (company.getEmail() != null ? company.getEmail() : "-"), normalFont);
        kompContact.setAlignment(Element.ALIGN_CENTER);
        document.add(kompContact);

        document.add(new Paragraph("\n----------------------------------------------------------------------------------------------------------------------------------\n"));
    }

    public byte[] generateInvoicePdf(Long orderId) {
        OrderSewa order = orderSewaRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order sewa tidak ditemukan"));

        CompanyProfile company = getCompanyProfile();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Panggil Header Dinamis
            addHeaderCompanyInfo(document, company);

            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);

            // Judul Dokumen
            Paragraph docTitle = new Paragraph("INVOICE / BUKTI SEWA", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14));
            docTitle.setAlignment(Element.ALIGN_CENTER);
            document.add(docTitle);
            document.add(new Paragraph("\n"));

            // Informasi Order
            document.add(new Paragraph("No. Order: #" + order.getId(), boldFont));
            document.add(new Paragraph("Tipe Pemesan: " + order.getTipePemesan(), normalFont));
            if (order.getPelanggan() != null) {
                document.add(new Paragraph("Nama Pelanggan: " + order.getPelanggan().getNamaPelanggan(), normalFont));
            } else if (order.getVendor() != null) {
                document.add(new Paragraph("Nama Vendor: " + order.getVendor().getNamaVendor(), normalFont));
            }
            document.add(new Paragraph("Tanggal Mulai: " + order.getTanggalOrder(), normalFont));
            document.add(new Paragraph("Tanggal Selesai: " + order.getTanggalAcara(), normalFont));
            document.add(new Paragraph("Status Order: " + order.getStatusOrder(), normalFont));

            document.add(new Paragraph("\n"));

            // Total Biaya
            Paragraph total = new Paragraph("Total Nominal: Rp " + order.getTotalNominal(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
            document.add(total);

            document.add(new Paragraph("\n\n"));

            // Catatan / Footer Invoice
            Paragraph footer = new Paragraph("Catatan: " + (order.getCatatan() != null ? order.getCatatan() : "-"), normalFont);
            document.add(footer);

            // Footer Dinamis dari Database Company Profile
            String customFooter = company.getCatatanFooterInvoice() != null
                    ? company.getCatatanFooterInvoice()
                    : "Terima kasih telah mempercayakan kebutuhan sewa Anda kepada kami.";

            Paragraph companyFooter = new Paragraph("\n\n" + customFooter, FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9));
            companyFooter.setAlignment(Element.ALIGN_CENTER);
            document.add(companyFooter);

            document.close();
        } catch (DocumentException e) {
            throw new RuntimeException("Gagal menghasilkan file PDF Invoice: " + e.getMessage());
        }

        return out.toByteArray();
    }

    public byte[] generateSuratJalanPdf(Long orderId) {
        OrderSewa order = orderSewaRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order sewa tidak ditemukan"));

        CompanyProfile company = getCompanyProfile();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Panggil Header Dinamis
            addHeaderCompanyInfo(document, company);

            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);

            // Judul Dokumen Surat Jalan
            Paragraph docTitle = new Paragraph("SURAT JALAN / BUKTI PENGIRIMAN", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14));
            docTitle.setAlignment(Element.ALIGN_CENTER);
            document.add(docTitle);
            document.add(new Paragraph("\n"));

            // Informasi Pengiriman & Order
            document.add(new Paragraph("No. Order     : #" + order.getId(), boldFont));
            document.add(new Paragraph("Tanggal Kirim : " + (order.getWaktuTerkirim() != null ? order.getWaktuTerkirim() : order.getTanggalOrder()), normalFont));
            document.add(new Paragraph("Tipe Pemesan  : " + order.getTipePemesan(), normalFont));

            if (order.getPelanggan() != null) {
                document.add(new Paragraph("Kepada (Pelanggan) : " + order.getPelanggan().getNamaPelanggan() + " (Telp: " + order.getPelanggan().getKontak() + ")", normalFont));
                document.add(new Paragraph("Alamat Tujuan      : " + order.getPelanggan().getAlamat(), normalFont));
            } else if (order.getVendor() != null) {
                document.add(new Paragraph("Kepada (Vendor)    : " + order.getVendor().getNamaVendor(), normalFont));
            }

            document.add(new Paragraph("\n"));
            document.add(new Paragraph("Informasi Petugas Pengantar:", boldFont));
            document.add(new Paragraph("- Petugas 1 : " + (order.getPetugas1() != null ? order.getPetugas1().getNamaLengkap() : "-"), normalFont));
            document.add(new Paragraph("- Petugas 2 : " + (order.getPetugas2() != null ? order.getPetugas2().getNamaLengkap() : "-"), normalFont));

            document.add(new Paragraph("\n"));
            document.add(new Paragraph("Catatan Pengiriman / Keterangan Barang:", boldFont));
            document.add(new Paragraph(order.getCatatan() != null ? order.getCatatan() : "-", normalFont));

            document.add(new Paragraph("\n\n"));

            // Tabel Tanda Tangan
            PdfPTable signTable = new PdfPTable(2);
            signTable.setWidthPercentage(100);
            signTable.setWidths(new float[]{1f, 1f});

            // Kolom Kiri: Penerima
            PdfPCell leftCell = new PdfPCell();
            leftCell.setBorder(PdfPCell.NO_BORDER);
            leftCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            leftCell.addElement(new Paragraph("Penerima,\n\n\n\n", normalFont));
            leftCell.addElement(new Paragraph("(......................................)", normalFont));
            signTable.addCell(leftCell);

            // Kolom Kanan: Tanda Tangan Owner (Mengambil dari CompanyProfile)
            PdfPCell rightCell = new PdfPCell();
            rightCell.setBorder(PdfPCell.NO_BORDER);
            rightCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            rightCell.addElement(new Paragraph("Hormat Kami,\n" + (company.getNamaPerusahaan() != null ? company.getNamaPerusahaan() : "") + "\n\n", normalFont));

            if (company.getSignatureUrl() != null && !company.getSignatureUrl().isEmpty()) {
                try {
                    Image signatureImg = Image.getInstance(company.getSignatureUrl());
                    signatureImg.scaleToFit(90, 40);
                    rightCell.addElement(signatureImg);
                } catch (Exception e) {
                    rightCell.addElement(new Phrase("(Tanda Tangan)\n", normalFont));
                }
            } else {
                rightCell.addElement(new Phrase("\n\n", normalFont));
            }

            rightCell.addElement(new Phrase("Owner / Admin", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9)));
            signTable.addCell(rightCell);

            document.add(signTable);

            // Footer Surat Jalan Dinamis dari Company Profile
            document.add(new Paragraph("\n\n"));
            String customFooter = company.getCatatanFooterSuratJalan() != null
                    ? company.getCatatanFooterSuratJalan()
                    : "Barang telah diterima dalam keadaan baik dan lengkap. Harap dicek kembali sebelum petugas meninggalkan lokasi.";

            Paragraph footer = new Paragraph(customFooter, FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9));
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
        } catch (DocumentException e) {
            throw new RuntimeException("Gagal menghasilkan file PDF Surat Jalan: " + e.getMessage());
        }

        return out.toByteArray();
    }
}