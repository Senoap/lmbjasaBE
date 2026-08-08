package com.lmb.backend.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.lmb.backend.entity.CompanyProfile;
import com.lmb.backend.entity.Invoice;
import com.lmb.backend.entity.OrderSewa;
import com.lmb.backend.entity.PdfSettings;
import com.lmb.backend.repository.CompanyProfileRepository;
import com.lmb.backend.repository.InvoiceRepository;
import com.lmb.backend.repository.OrderSewaRepository;
import com.lmb.backend.repository.PdfSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

@Service
public class PdfGeneratorService {

    @Autowired
    private OrderSewaRepository orderSewaRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private CompanyProfileRepository companyProfileRepository;

    @Autowired
    private PdfSettingsRepository pdfSettingsRepository;

    private CompanyProfile getCompanyProfile() {
        return companyProfileRepository.findAll().stream().findFirst()
                .orElseGet(CompanyProfile::new);
    }

    private PdfSettings getPdfSettings(String documentType) {
        return pdfSettingsRepository.findByDocumentType(documentType)
                .orElseGet(PdfSettings::new);
    }

    // Helper untuk inisialisasi dokumen sesuai ukuran kertas, orientasi, dan margin dari DB
    private Document createDocumentWithSettings(PdfSettings settings, ByteArrayOutputStream out) {
        Rectangle pageSize = PageSize.A4;

        if ("Letter".equalsIgnoreCase(settings.getPaperSize())) {
            pageSize = PageSize.LETTER;
        } else if ("F4".equalsIgnoreCase(settings.getPaperSize())) {
            pageSize = new Rectangle(595.27f, 935.43f);
        }

        if ("landscape".equalsIgnoreCase(settings.getOrientation())) {
            pageSize = pageSize.rotate();
        }

        float marginLeft = Float.parseFloat(settings.getMarginLeft() != null ? settings.getMarginLeft() : "20") * 2.83f;
        float marginRight = Float.parseFloat(settings.getMarginRight() != null ? settings.getMarginRight() : "20") * 2.83f;
        float marginTop = Float.parseFloat(settings.getMarginTop() != null ? settings.getMarginTop() : "20") * 2.83f;
        float marginBottom = Float.parseFloat(settings.getMarginBottom() != null ? settings.getMarginBottom() : "20") * 2.83f;

        Document document = new Document(pageSize, marginLeft, marginRight, marginTop, marginBottom);
        try {
            PdfWriter.getInstance(document, out);
        } catch (DocumentException e) {
            throw new RuntimeException("Gagal menginisialisasi PDF Writer: " + e.getMessage());
        }
        return document;
    }

    // Render Watermark Latar Belakang
    private void renderWatermark(PdfWriter writer, PdfSettings settings) {
        if (settings.isShowWatermark() && settings.getWatermarkText() != null && !settings.getWatermarkText().isEmpty()) {
            try {
                PdfContentByte canvas = writer.getDirectContentUnder();
                canvas.saveState();
                PdfGState gs = new PdfGState();
                gs.setFillOpacity(0.12f);
                canvas.setGState(gs);

                BaseFont bf = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.WINANSI, BaseFont.EMBEDDED);
                canvas.beginText();
                canvas.setFontAndSize(bf, 45);
                canvas.showTextAligned(Element.ALIGN_CENTER, settings.getWatermarkText().toUpperCase(), 300, 400, 45);
                canvas.endText();
                canvas.restoreState();
            } catch (Exception e) {
                // Ignore watermark error
            }
        }
    }

    public byte[] generateInvoicePdf(Long invoiceId) {
        // 1. Ambil langsung data Invoice berdasarkan ID Invoice-nya (Bukan Order ID)
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice tidak ditemukan"));

        // 2. Ambil Order Sewa melalui relasi di invoice
        OrderSewa order = invoice.getOrderSewa();
        if (order == null) {
            throw new RuntimeException("Data order sewa terkait invoice tidak ditemukan");
        }

        CompanyProfile company = getCompanyProfile();
        PdfSettings settings = getPdfSettings("INVOICE");

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = createDocumentWithSettings(settings, out);

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();

            renderWatermark(writer, settings);

            Color primaryBlue = new Color(37, 99, 235);
            Color textDark = new Color(30, 41, 59);
            Color textMuted = new Color(100, 116, 139);
            Color bgLight = new Color(248, 250, 252);
            Color borderColor = new Color(226, 232, 240);

            // ================= 1. HEADER =================
            if (settings.isIncludeHeader()) {
                PdfPTable headerTable = new PdfPTable(2);
                headerTable.setWidthPercentage(100);
                headerTable.setWidths(new float[]{3f, 2f});

                PdfPCell leftHeader = new PdfPCell();
                leftHeader.setBorder(Rectangle.NO_BORDER);

                if (settings.isShowLogo()) {
                    Paragraph logoText = new Paragraph("[LOGO]", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, primaryBlue));
                    logoText.setSpacingAfter(2);
                    leftHeader.addElement(logoText);
                }
                if (settings.isShowCompanyName()) {
                    Paragraph compName = new Paragraph(company.getNamaPerusahaan() != null ? company.getNamaPerusahaan() : "PT. NAMA PERUSAHAAN", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, textDark));
                    leftHeader.addElement(compName);
                }
                if (settings.isShowCompanyAddress()) {
                    Paragraph compAddr = new Paragraph(company.getAlamat() != null ? company.getAlamat() : "Alamat Perusahaan", FontFactory.getFont(FontFactory.HELVETICA, 8, textMuted));
                    leftHeader.addElement(compAddr);
                }
                headerTable.addCell(leftHeader);

                PdfPCell rightHeader = new PdfPCell();
                rightHeader.setBorder(Rectangle.NO_BORDER);
                rightHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);

                Paragraph invTitle = new Paragraph("INVOICE SEWA", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, primaryBlue));
                invTitle.setAlignment(Element.ALIGN_RIGHT);
                rightHeader.addElement(invTitle);

                // 👈 Nomor Invoice Asli dari tbl_invoice
                String noDoc = (invoice.getNoInvoice() != null && !invoice.getNoInvoice().isEmpty())
                        ? invoice.getNoInvoice()
                        : "#INV-SAMPLE";
                Paragraph invNo = new Paragraph(noDoc, FontFactory.getFont(FontFactory.HELVETICA, 7, textMuted));
                invNo.setAlignment(Element.ALIGN_RIGHT);
                rightHeader.addElement(invNo);

                // 👈 Tanggal Jatuh Tempo (Due Date)
                if (settings.isShowDueDate() && invoice.getJatuhTempo() != null) {
                    Paragraph dueDate = new Paragraph("Due: " + invoice.getJatuhTempo().toLocalDate(), FontFactory.getFont(FontFactory.HELVETICA, 7, new Color(220, 38, 38)));
                    dueDate.setAlignment(Element.ALIGN_RIGHT);
                    rightHeader.addElement(dueDate);
                }
                headerTable.addCell(rightHeader);

                document.add(headerTable);

                Paragraph line = new Paragraph("----------------------------------------------------------------------------------------------------------------------------------", FontFactory.getFont(FontFactory.HELVETICA, 7, textMuted));
                line.setSpacingAfter(8);
                document.add(line);
            }

            // ================= 2. BODY =================
            if (settings.isIncludeBody() && (settings.isShowCustomerName() || settings.isShowTipePelanggan() || settings.isShowTanggalAcara() || settings.isShowAlamatAcara())) {
                PdfPTable bodyCard = new PdfPTable(1);
                bodyCard.setWidthPercentage(100);

                PdfPCell cardCell = new PdfPCell();
                cardCell.setBackgroundColor(bgLight);
                cardCell.setBorderColor(borderColor);
                cardCell.setBorderWidth(1);
                cardCell.setPadding(6);

                Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 8, textDark);

                if (settings.isShowCustomerName()) {
                    String namaPihak = "-";
                    if (order.getPelanggan() != null) namaPihak = order.getPelanggan().getNamaPelanggan();
                    else if (order.getVendor() != null) namaPihak = order.getVendor().getNamaVendor();
                    cardCell.addElement(new Paragraph("Pelanggan: " + namaPihak, bodyFont));
                }
                if (settings.isShowTipePelanggan()) {
                    cardCell.addElement(new Paragraph("Tipe: " + order.getTipePemesan(), bodyFont));
                }
                if (settings.isShowTanggalAcara()) {
                    cardCell.addElement(new Paragraph("Tgl Acara: " + order.getTanggalAcara(), bodyFont));
                }
                if (settings.isShowAlamatAcara()) {
                    cardCell.addElement(new Paragraph("Lokasi Acara: " + (order.getAlamatAcara() != null ? order.getAlamatAcara() : "-"), bodyFont));
                }

                bodyCard.addCell(cardCell);
                bodyCard.setSpacingAfter(8);
                document.add(bodyCard);
            }

            // ================= 3. TABEL RINCIAN BARANG =================
            PdfPTable itemsTable = new PdfPTable(2);
            itemsTable.setWidthPercentage(100);
            itemsTable.setWidths(new float[]{3f, 1f});

            PdfPCell th1 = new PdfPCell(new Phrase("KETERANGAN", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, textMuted)));
            th1.setBackgroundColor(bgLight);
            th1.setBorderColor(borderColor);
            th1.setPadding(5);
            itemsTable.addCell(th1);

            PdfPCell th2 = new PdfPCell(new Phrase("TOTAL", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, textMuted)));
            th2.setHorizontalAlignment(Element.ALIGN_RIGHT);
            th2.setBackgroundColor(bgLight);
            th2.setBorderColor(borderColor);
            th2.setPadding(5);
            itemsTable.addCell(th2);

            if (order.getOrderSewaDetails() != null && !order.getOrderSewaDetails().isEmpty()) {
                for (var detail : order.getOrderSewaDetails()) {
                    String namaBarang = detail.getBarang() != null ? detail.getBarang().getNamaBarang() : "Alat Pesta";
                    String ket = namaBarang + " (" + detail.getJumlahSewa() + " Unit)";
                    String sub = "Rp " + detail.getSubtotal();

                    PdfPCell td1 = new PdfPCell(new Phrase(ket, FontFactory.getFont(FontFactory.HELVETICA, 8, textDark)));
                    td1.setBorderColor(borderColor);
                    td1.setPadding(5);
                    itemsTable.addCell(td1);

                    PdfPCell td2 = new PdfPCell(new Phrase(sub, FontFactory.getFont(FontFactory.HELVETICA, 8, textDark)));
                    td2.setHorizontalAlignment(Element.ALIGN_RIGHT);
                    td2.setBorderColor(borderColor);
                    td2.setPadding(5);
                    itemsTable.addCell(td2);
                }
            } else {
                PdfPCell td1 = new PdfPCell(new Phrase("Sewa Alat Pesta (Paket A)", FontFactory.getFont(FontFactory.HELVETICA, 8, textDark)));
                td1.setBorderColor(borderColor);
                td1.setPadding(5);
                itemsTable.addCell(td1);

                PdfPCell td2 = new PdfPCell(new Phrase("Rp " + invoice.getTotalTagihan(), FontFactory.getFont(FontFactory.HELVETICA, 8, textDark)));
                td2.setHorizontalAlignment(Element.ALIGN_RIGHT);
                td2.setBorderColor(borderColor);
                td2.setPadding(5);
                itemsTable.addCell(td2);
            }
            itemsTable.setSpacingAfter(10);
            document.add(itemsTable);

            // ================= 4. FOOTER & CATATAN =================
            if (settings.isIncludeFooter()) {
                if (settings.isShowNotes()) {
                    String customNote = (company.getCatatanFooterInvoice() != null && !company.getCatatanFooterInvoice().isEmpty())
                            ? company.getCatatanFooterInvoice()
                            : "Pembayaran mohon dilakukan tepat waktu.";

                    PdfPTable noteTable = new PdfPTable(1);
                    noteTable.setWidthPercentage(100);
                    PdfPCell noteCell = new PdfPCell(new Phrase("Catatan: " + customNote, FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 7, textMuted)));
                    noteCell.setBackgroundColor(bgLight);
                    noteCell.setBorderColor(borderColor);
                    noteCell.setPadding(4);
                    noteTable.addCell(noteCell);
                    noteTable.setSpacingAfter(15);
                    document.add(noteTable);
                }

                if (settings.isShowSignature() && settings.isIncludeSignature()) {
                    PdfPTable signTable = new PdfPTable(2);
                    signTable.setWidthPercentage(100);
                    signTable.setWidths(new float[]{3f, 1f});

                    PdfPCell emptyCell = new PdfPCell(new Phrase(""));
                    emptyCell.setBorder(Rectangle.NO_BORDER);
                    signTable.addCell(emptyCell);

                    PdfPCell signCell = new PdfPCell();
                    signCell.setBorder(Rectangle.NO_BORDER);
                    signCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    signCell.addElement(new Paragraph("Jakarta, " + java.time.LocalDate.now(), FontFactory.getFont(FontFactory.HELVETICA, 7, textMuted)));

                    Paragraph lineSign = new Paragraph("------------------------", FontFactory.getFont(FontFactory.HELVETICA, 8, textMuted));
                    lineSign.setAlignment(Element.ALIGN_CENTER);
                    lineSign.setSpacingBefore(15);
                    signCell.addElement(lineSign);

                    signCell.addElement(new Paragraph("Management", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, textDark)));
                    signTable.addCell(signCell);

                    document.add(signTable);
                }
            }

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
        PdfSettings settings = getPdfSettings("SURAT_JALAN"); // 👈 Ambil setting khusus Surat Jalan

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = createDocumentWithSettings(settings, out);

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();

            renderWatermark(writer, settings);

            Color primaryBlue = new Color(37, 99, 235);
            Color textDark = new Color(30, 41, 59);
            Color textMuted = new Color(100, 116, 139);
            Color bgLight = new Color(248, 250, 252);
            Color borderColor = new Color(226, 232, 240);

            // ================= 1. HEADER =================
            if (settings.isIncludeHeader()) {
                PdfPTable headerTable = new PdfPTable(2);
                headerTable.setWidthPercentage(100);
                headerTable.setWidths(new float[]{3f, 2f});

                PdfPCell leftHeader = new PdfPCell();
                leftHeader.setBorder(Rectangle.NO_BORDER);

                if (settings.isShowLogo()) {
                    Paragraph logoText = new Paragraph("[LOGO]", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, primaryBlue));
                    logoText.setSpacingAfter(2);
                    leftHeader.addElement(logoText);
                }
                if (settings.isShowCompanyName()) {
                    Paragraph compName = new Paragraph(company.getNamaPerusahaan() != null ? company.getNamaPerusahaan() : "PT. NAMA PERUSAHAAN", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, textDark));
                    leftHeader.addElement(compName);
                }
                if (settings.isShowCompanyAddress()) {
                    Paragraph compAddr = new Paragraph(company.getAlamat() != null ? company.getAlamat() : "Alamat Perusahaan", FontFactory.getFont(FontFactory.HELVETICA, 8, textMuted));
                    leftHeader.addElement(compAddr);
                }
                headerTable.addCell(leftHeader);

                PdfPCell rightHeader = new PdfPCell();
                rightHeader.setBorder(Rectangle.NO_BORDER);
                rightHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);

                Paragraph sjTitle = new Paragraph("SURAT JALAN", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, primaryBlue));
                sjTitle.setAlignment(Element.ALIGN_RIGHT);
                rightHeader.addElement(sjTitle);

                Paragraph sjNo = new Paragraph("#SJ-" + order.getId(), FontFactory.getFont(FontFactory.HELVETICA, 7, textMuted));
                sjNo.setAlignment(Element.ALIGN_RIGHT);
                rightHeader.addElement(sjNo);

                headerTable.addCell(rightHeader);
                document.add(headerTable);

                Paragraph line = new Paragraph("----------------------------------------------------------------------------------------------------------------------------------", FontFactory.getFont(FontFactory.HELVETICA, 7, textMuted));
                line.setSpacingAfter(8);
                document.add(line);
            }

            // ================= 2. BODY =================
            if (settings.isIncludeBody()) {
                PdfPTable bodyCard = new PdfPTable(1);
                bodyCard.setWidthPercentage(100);

                PdfPCell cardCell = new PdfPCell();
                cardCell.setBackgroundColor(bgLight);
                cardCell.setBorderColor(borderColor);
                cardCell.setBorderWidth(1);
                cardCell.setPadding(6);

                Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 8, textDark);

                cardCell.addElement(new Paragraph("No. Order: #" + order.getId(), bodyFont));
                if (settings.isShowCustomerName()) {
                    String namaPihak = order.getPelanggan() != null ? order.getPelanggan().getNamaPelanggan() : (order.getVendor() != null ? order.getVendor().getNamaVendor() : "-");                    cardCell.addElement(new Paragraph("Penerima: " + namaPihak, bodyFont));
                }
                if (settings.isShowAlamatAcara()) {
                    cardCell.addElement(new Paragraph("Alamat Tujuan: " + (order.getAlamatAcara() != null ? order.getAlamatAcara() : "-"), bodyFont));
                }
                if (settings.isShowTanggalAcara()) {
                    cardCell.addElement(new Paragraph("Tanggal Acara: " + order.getTanggalAcara(), bodyFont));
                }

                bodyCard.addCell(cardCell);
                bodyCard.setSpacingAfter(8);
                document.add(bodyCard);
            }

            // ================= 3. TABEL BARANG =================
            PdfPTable itemsTable = new PdfPTable(2);
            itemsTable.setWidthPercentage(100);
            itemsTable.setWidths(new float[]{3f, 1f});

            PdfPCell th1 = new PdfPCell(new Phrase("KETERANGAN BARANG", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, textMuted)));
            th1.setBackgroundColor(bgLight);
            th1.setBorderColor(borderColor);
            th1.setPadding(5);
            itemsTable.addCell(th1);

            PdfPCell th2 = new PdfPCell(new Phrase("JUMLAH", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, textMuted)));
            th2.setHorizontalAlignment(Element.ALIGN_RIGHT);
            th2.setBackgroundColor(bgLight);
            th2.setBorderColor(borderColor);
            th2.setPadding(5);
            itemsTable.addCell(th2);

            if (order.getOrderSewaDetails() != null && !order.getOrderSewaDetails().isEmpty()) {
                for (var detail : order.getOrderSewaDetails()) {
                    String namaBarang = detail.getBarang() != null ? detail.getBarang().getNamaBarang() : "Alat Pesta";
                    String ket = namaBarang;
                    String jumlah = detail.getJumlahSewa() + " Unit";

                    PdfPCell td1 = new PdfPCell(new Phrase(ket, FontFactory.getFont(FontFactory.HELVETICA, 8, textDark)));
                    td1.setBorderColor(borderColor);
                    td1.setPadding(5);
                    itemsTable.addCell(td1);

                    PdfPCell td2 = new PdfPCell(new Phrase(jumlah, FontFactory.getFont(FontFactory.HELVETICA, 8, textDark)));
                    td2.setHorizontalAlignment(Element.ALIGN_RIGHT);
                    td2.setBorderColor(borderColor);
                    td2.setPadding(5);
                    itemsTable.addCell(td2);
                }
            }
            itemsTable.setSpacingAfter(10);
            document.add(itemsTable);

            // ================= 4. FOOTER & TANDA TANGAN =================
            if (settings.isIncludeFooter()) {
                if (settings.isShowNotes()) {
                    String customNote = (company.getCatatanFooterSuratJalan() != null && !company.getCatatanFooterSuratJalan().isEmpty())
                            ? company.getCatatanFooterSuratJalan()
                            : "Barang telah diterima dalam keadaan baik.";

                    PdfPTable noteTable = new PdfPTable(1);
                    noteTable.setWidthPercentage(100);
                    PdfPCell noteCell = new PdfPCell(new Phrase("Catatan: " + customNote, FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 7, textMuted)));
                    noteCell.setBackgroundColor(bgLight);
                    noteCell.setBorderColor(borderColor);
                    noteCell.setPadding(4);
                    noteTable.addCell(noteCell);
                    noteTable.setSpacingAfter(15);
                    document.add(noteTable);
                }

                if (settings.isShowSignature() && settings.isIncludeSignature()) {
                    PdfPTable signTable = new PdfPTable(2);
                    signTable.setWidthPercentage(100);
                    signTable.setWidths(new float[]{1f, 1f});

                    PdfPCell leftSign = new PdfPCell();
                    leftSign.setBorder(Rectangle.NO_BORDER);
                    leftSign.addElement(new Paragraph("Penerima,\n\n\n------------------------", FontFactory.getFont(FontFactory.HELVETICA, 7, textMuted)));
                    signTable.addCell(leftSign);

                    PdfPCell rightSign = new PdfPCell();
                    rightSign.setBorder(Rectangle.NO_BORDER);
                    rightSign.setHorizontalAlignment(Element.ALIGN_RIGHT);
                    rightSign.addElement(new Paragraph("Hormat Kami,\n\n\n------------------------\nManagement", FontFactory.getFont(FontFactory.HELVETICA, 7, textMuted)));
                    signTable.addCell(rightSign);

                    document.add(signTable);
                }
            }

            document.close();
        } catch (DocumentException e) {
            throw new RuntimeException("Gagal menghasilkan file PDF Surat Jalan: " + e.getMessage());
        }

        return out.toByteArray();
    }
}