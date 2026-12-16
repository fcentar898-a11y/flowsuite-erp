package com.flowsuite;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.stereotype.Service;
import java.awt.Color;
import java.io.ByteArrayOutputStream;

@Service
public class PdfExportService {
    public byte[] generateInvoicePdf(Invoice inv) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 42, 42, 42, 42);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = new Font(Font.HELVETICA, 22, Font.BOLD, new Color(15, 23, 42));
            Font subFont = new Font(Font.HELVETICA, 10, Font.NORMAL, new Color(100, 116, 139));
            Font boldFont = new Font(Font.HELVETICA, 11, Font.BOLD, new Color(30, 41, 59));
            Font regFont = new Font(Font.HELVETICA, 11, Font.NORMAL, new Color(30, 41, 59));

            Paragraph header = new Paragraph("FLOWSUITE ERP — TAX INVOICE", titleFont);
            header.setSpacingAfter(4);
            doc.add(header);
            doc.add(new Paragraph("Invoice #: " + inv.getInvoiceNumber() + "   |   Status: " + inv.getStatus(), boldFont));
            doc.add(new Paragraph("Issue Date: " + inv.getIssueDate() + "   |   Due Date: " + inv.getDueDate(), subFont));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Billed To: " + inv.getClientName(), boldFont));
            doc.add(new Paragraph("Project: " + inv.getProjectName(), regFont));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3f, 1f});

            PdfPCell c1 = new PdfPCell(new Phrase("Description", boldFont));
            c1.setBackgroundColor(new Color(241, 245, 249));
            c1.setPadding(10);
            PdfPCell c2 = new PdfPCell(new Phrase("Amount (USD)", boldFont));
            c2.setBackgroundColor(new Color(241, 245, 249));
            c2.setPadding(10);
            table.addCell(c1);
            table.addCell(c2);

            PdfPCell d1 = new PdfPCell(new Phrase("Professional Services — " + inv.getProjectName(), regFont));
            d1.setPadding(10);
            PdfPCell d2 = new PdfPCell(new Phrase("$" + String.format("%.2f", inv.getSubtotal()), regFont));
            d2.setPadding(10);
            table.addCell(d1);
            table.addCell(d2);

            double taxAmt = inv.getTotalAmount() - inv.getSubtotal();
            PdfPCell t1 = new PdfPCell(new Phrase("VAT / Tax (" + inv.getTaxPercent() + "%)", regFont));
            t1.setPadding(10);
            PdfPCell t2 = new PdfPCell(new Phrase("$" + String.format("%.2f", taxAmt), regFont));
            t2.setPadding(10);
            table.addCell(t1);
            table.addCell(t2);

            PdfPCell tot1 = new PdfPCell(new Phrase("TOTAL DUE", boldFont));
            tot1.setPadding(10);
            tot1.setBackgroundColor(new Color(239, 246, 255));
            PdfPCell tot2 = new PdfPCell(new Phrase("$" + String.format("%.2f", inv.getTotalAmount()), boldFont));
            tot2.setPadding(10);
            tot2.setBackgroundColor(new Color(239, 246, 255));
            table.addCell(tot1);
            table.addCell(tot2);

            doc.add(table);
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Generated automatically by FlowSuite ERP SaaS.", subFont));
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("PDF generation error", e);
        }
    }
}
