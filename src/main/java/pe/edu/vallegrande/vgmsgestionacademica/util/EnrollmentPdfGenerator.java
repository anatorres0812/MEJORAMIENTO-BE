
package pe.edu.vallegrande.vgmsgestionacademica.util;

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

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.List;

public final class EnrollmentPdfGenerator {

    private EnrollmentPdfGenerator() {}

    public static byte[] generate(
            String[] headers,
            List<String[]> rows,
            String title) throws DocumentException {

        if (headers == null || headers.length == 0 || rows == null) {
            throw new IllegalArgumentException(
                    "Datos inválidos para generar el reporte de matrículas.");
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 15, 15, 25, 25);

        try {
            PdfWriter.getInstance(document, output);
            document.open();

            document.add(buildBanner(title));
            document.add(buildTable(headers, rows));
            document.add(buildFooter(rows.size()));

        } finally {
            if (document.isOpen()) document.close();
        }

        return output.toByteArray();
    }

    private static PdfPTable buildBanner(String title) {
        PdfPTable banner = new PdfPTable(1);
        banner.setWidthPercentage(100);

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, PdfStyle.TITLE_FONT_SIZE, Color.WHITE);
        PdfPCell cell = new PdfPCell(
                new Phrase(title != null ? title : "REPORTE DE MATRÍCULAS", titleFont));
        cell.setBackgroundColor(PdfStyle.TITLE_BG);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(PdfStyle.TITLE_PADDING);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        banner.addCell(cell);
        return banner;
    }

    private static PdfPTable buildTable(String[] headers, List<String[]> rows)
            throws DocumentException {
        PdfPTable table = new PdfPTable(headers.length);
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        table.setSpacingBefore(PdfStyle.TABLE_SPACING_BEFORE);

        float[] widths = new float[headers.length];
        Arrays.fill(widths, 1f);
        table.setWidths(widths);

        addHeaderCells(table, headers);

        Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, PdfStyle.DATA_FONT_SIZE, Color.BLACK);
        addDataRows(table, rows, headers.length, dataFont);
        return table;
    }

    private static void addHeaderCells(PdfPTable table, String[] headers) {
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, PdfStyle.HEADER_FONT_SIZE, Color.WHITE);
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(
                    new Phrase(header != null ? header : "", headerFont));
            cell.setBackgroundColor(PdfStyle.HEADER_BG);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setPadding(PdfStyle.HEADER_CELL_PADDING);
            table.addCell(cell);
        }
    }

    private static Paragraph buildFooter(int rowCount) {
        Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, PdfStyle.FOOTER_FONT_SIZE, Color.GRAY);
        Paragraph footer = new Paragraph(
                "Total de matrículas: " + rowCount
                + " | Sistema de Gestión Académica 20973",
                footerFont);
        footer.setAlignment(Element.ALIGN_RIGHT);
        footer.setSpacingBefore(PdfStyle.FOOTER_SPACING_BEFORE);
        return footer;
    }

    private static void addDataRows(PdfPTable table, List<String[]> rows,
                                     int columnCount, Font dataFont) {
        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
            Color background = rowIndex % 2 == 0 ? Color.WHITE : PdfStyle.EVEN_ROW_BG;
            addDataRow(table, rows.get(rowIndex), columnCount, dataFont, background);
        }
    }

    private static void addDataRow(PdfPTable table, String[] row,
                                    int columnCount, Font dataFont, Color background) {
        for (int colIndex = 0; colIndex < columnCount; colIndex++) {
            String value = row != null && colIndex < row.length && row[colIndex] != null ? row[colIndex] : "";
            PdfPCell cell = new PdfPCell(new Phrase(value, dataFont));
            cell.setBackgroundColor(background);
            cell.setPadding(PdfStyle.DATA_CELL_PADDING);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
    }
}
