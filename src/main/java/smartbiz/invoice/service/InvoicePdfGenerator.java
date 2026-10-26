package smartbiz.invoice.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import smartbiz.invoice.dto.InvoiceItemResponse;
import smartbiz.invoice.dto.InvoiceResponse;

@Component
public class InvoicePdfGenerator {

    private static final Font TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
    private static final Font HEADING = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
    private static final Font NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font SMALL = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
    private static final Font HEADER_CELL =
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);

    @Value("${smartbiz.business.name:Smart-Biz}")
    private String businessName;

    @Value("${smartbiz.business.address:}")
    private String businessAddress;

    @Value("${smartbiz.business.gstin:}")
    private String businessGstin;

    public byte[] generate(InvoiceResponse invoice) {

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            addHeader(document, invoice);
            addParties(document, invoice);
            addItems(document, invoice);
            addTotals(document, invoice);

            Paragraph footer = new Paragraph("Thank you for your business.", SMALL);
            footer.setSpacingBefore(24);
            document.add(footer);

            document.close();
        } catch (DocumentException e) {
            throw new IllegalStateException("Could not generate invoice PDF", e);
        }

        return out.toByteArray();
    }

    private void addHeader(Document document, InvoiceResponse invoice) throws DocumentException {

        Paragraph title = new Paragraph(
                invoice.getStatus().name().equals("CANCELLED") ? "INVOICE (CANCELLED)" : "TAX INVOICE",
                TITLE);
        document.add(title);

        document.add(new Paragraph(businessName, HEADING));

        if (!businessAddress.isBlank()) {
            document.add(new Paragraph(businessAddress, SMALL));
        }

        if (!businessGstin.isBlank()) {
            document.add(new Paragraph("GSTIN: " + businessGstin, SMALL));
        }
    }

    private void addParties(Document document, InvoiceResponse invoice) throws DocumentException {

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(16);
        table.setSpacingAfter(12);

        Phrase billTo = new Phrase();
        billTo.add(new Phrase("Bill to\n", HEADING));
        billTo.add(new Phrase(invoice.getCustomerName() + "\n", NORMAL));
        appendIfPresent(billTo, invoice.getCustomerAddress());
        appendIfPresent(billTo, invoice.getCustomerPhone());
        appendIfPresent(billTo, invoice.getCustomerEmail());

        Phrase details = new Phrase();
        details.add(new Phrase("Invoice no: " + invoice.getInvoiceNumber() + "\n", NORMAL));
        details.add(new Phrase("Sale ref: " + invoice.getSalesOrderNumber() + "\n", NORMAL));
        details.add(new Phrase("Issue date: " + invoice.getIssueDate() + "\n", NORMAL));
        details.add(new Phrase("Due date: " + invoice.getDueDate() + "\n", NORMAL));
        details.add(new Phrase("Status: " + invoice.getStatus() + "\n", NORMAL));

        table.addCell(borderless(billTo, Element.ALIGN_LEFT));
        table.addCell(borderless(details, Element.ALIGN_RIGHT));

        document.add(table);
    }

    private void addItems(Document document, InvoiceResponse invoice) throws DocumentException {

        PdfPTable table = new PdfPTable(new float[] {4f, 1f, 1.6f, 1f, 1.5f, 1.8f});
        table.setWidthPercentage(100);

        for (String header : new String[] {"Item", "Qty", "Rate", "Tax %", "Tax", "Amount"}) {
            PdfPCell cell = new PdfPCell(new Phrase(header, HEADER_CELL));
            cell.setBackgroundColor(Color.DARK_GRAY);
            cell.setPadding(5);
            cell.setHorizontalAlignment(
                    header.equals("Item") ? Element.ALIGN_LEFT : Element.ALIGN_RIGHT);
            table.addCell(cell);
        }

        for (InvoiceItemResponse item : invoice.getItems()) {
            table.addCell(bodyCell(item.getProductName() + "\n" + item.getProductSku(), Element.ALIGN_LEFT));
            table.addCell(bodyCell(String.valueOf(item.getQuantity()), Element.ALIGN_RIGHT));
            table.addCell(bodyCell(money(item.getUnitPrice()), Element.ALIGN_RIGHT));
            table.addCell(bodyCell(item.getTaxPercent().stripTrailingZeros().toPlainString() + "%",
                    Element.ALIGN_RIGHT));
            table.addCell(bodyCell(money(item.getLineTax()), Element.ALIGN_RIGHT));
            table.addCell(bodyCell(money(item.getLineTotal()), Element.ALIGN_RIGHT));
        }

        document.add(table);
    }

    private void addTotals(Document document, InvoiceResponse invoice) throws DocumentException {

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(45);
        table.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.setSpacingBefore(12);

        addTotalRow(table, "Subtotal", money(invoice.getSubtotal()), false);
        addTotalRow(table, "Tax", money(invoice.getTax()), false);
        addTotalRow(table, "Total", money(invoice.getTotal()), true);
        addTotalRow(table, "Paid", money(invoice.getAmountPaid()), false);
        addTotalRow(table, "Balance due", money(invoice.getBalance()), true);

        document.add(table);
    }

    private void addTotalRow(PdfPTable table, String label, String value, boolean bold) {
        Font font = bold ? HEADING : NORMAL;

        PdfPCell labelCell = new PdfPCell(new Phrase(label, font));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(3);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, font));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(3);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private PdfPCell borderless(Phrase phrase, int alignment) {
        PdfPCell cell = new PdfPCell(phrase);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(alignment);
        return cell;
    }

    private PdfPCell bodyCell(String text, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, NORMAL));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        return cell;
    }

    private void appendIfPresent(Phrase phrase, String value) {
        if (value != null && !value.isBlank()) {
            phrase.add(new Phrase(value + "\n", SMALL));
        }
    }

    private String money(BigDecimal amount) {
        return "Rs. " + String.format(Locale.US, "%,.2f", amount);
    }
}