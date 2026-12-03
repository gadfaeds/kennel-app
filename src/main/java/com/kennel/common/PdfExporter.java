package com.kennel.common;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import javax.swing.table.TableModel;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** Exports any TableModel (the one behind a report JTable) to a PDF file. */
public final class PdfExporter {

    private PdfExporter() {
    }

    public static void export(String title, TableModel model, File file) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            Document doc = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(doc, out);
            doc.open();

            doc.add(new Paragraph(title, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            doc.add(new Paragraph(" "));

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9);

            PdfPTable table = new PdfPTable(model.getColumnCount());
            table.setWidthPercentage(100);

            for (int c = 0; c < model.getColumnCount(); c++) {
                PdfPCell header = new PdfPCell(new Phrase(model.getColumnName(c), headerFont));
                header.setBackgroundColor(Color.LIGHT_GRAY);
                header.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(header);
            }
            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    Object value = model.getValueAt(r, c);
                    table.addCell(new PdfPCell(new Phrase(value == null ? "" : value.toString(), cellFont)));
                }
            }

            doc.add(table);
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("Could not build the PDF: " + e.getMessage(), e);
        }
    }
}