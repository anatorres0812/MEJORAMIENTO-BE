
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
import java.util.List;

public final class StudentPdfGenerator {

    private StudentPdfGenerator() {}

    public static byte[] generate(
            String[] headers,
            List<String[]> rows,
            String title) throws DocumentException {

        validate(headers, rows);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document(
                PageSize.A4.rotate(), 20, 20, 30, 30);

        try {
            PdfWriter.getInstance(document, output);
            document.open();

            document.add(createTitle(title));
            document.add(createDataTable(headers, rows));
            document.add(createFooter(rows.size()));

        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }

        return output.toByteArray();
    }

    private static void validate(String[] headers, List<String[]> rows) {
        if (headers == null || headers.length == 0) {
            throw new IllegalArgumentException(
                    "No existen columnas para generar el PDF.");
        }

        if (rows == null) {
            throw new IllegalArgumentException(
                    "La lista de estudiantes es nula.");
        }
    }

    private static Paragraph createTitle(String title) {
        Font font = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, PdfStyle.TITLE_FONT_SIZE, Color.WHITE);

        Paragraph paragraph = new Paragraph(
                title != null ? title : "REPORTE DE ESTUDIANTES", font);

        paragraph.setAlignment(Element.ALIGN_CENTER);
        paragraph.setSpacingAfter(PdfStyle.TITLE_SPACING_AFTER);

        PdfPTable banner = new PdfPTable(1);
        banner.setWidthPercentage(100);

        PdfPCell cell = new PdfPCell(paragraph);
        cell.setBackgroundColor(PdfStyle.TITLE_BG);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(PdfStyle.TITLE_PADDING);

        banner.addCell(cell);

        Paragraph container = new Paragraph();
        container.add(banner);
        return container;
    }

    private static PdfPTable createDataTable(
            String[] headers,
            List<String[]> rows) throws DocumentException {

        PdfPTable table = new PdfPTable(headers.length);
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        table.setSplitRows(true);
        table.setSpacingBefore(PdfStyle.TABLE_SPACING_BEFORE);

        float[] widths = new float[headers.length];
        java.util.Arrays.fill(widths, 1f);
        table.setWidths(widths);

        Font headerFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, PdfStyle.HEADER_FONT_SIZE, Color.WHITE);

        for (String header : headers) {
            PdfPCell cell = new PdfPCell(
                    new Phrase(header != null ? header : "", headerFont));

            cell.setBackgroundColor(PdfStyle.HEADER_BG);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setPadding(PdfStyle.HEADER_CELL_PADDING);

            table.addCell(cell);
        }

        Font dataFont = FontFactory.getFont(
                FontFactory.HELVETICA, PdfStyle.DATA_FONT_SIZE, Color.BLACK);

        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
            String[] row = rows.get(rowIndex);
            Color background = rowIndex % 2 == 0
                    ? Color.WHITE
                    : PdfStyle.EVEN_ROW_BG;

            for (int colIndex = 0; colIndex < headers.length; colIndex++) {
                String value = row != null && colIndex < row.length
                        && row[colIndex] != null
                        ? row[colIndex]
                        : "";

                PdfPCell cell = new PdfPCell(
                        new Phrase(value, dataFont));

                cell.setBackgroundColor(background);
                cell.setPadding(PdfStyle.DATA_CELL_PADDING);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);

                table.addCell(cell);
            }
        }

        return table;
    }

    private static Paragraph createFooter(int total) {
        Font font = FontFactory.getFont(
                FontFactory.HELVETICA_OBLIQUE, PdfStyle.FOOTER_FONT_SIZE, Color.GRAY);

        Paragraph footer = new Paragraph(
                "Total de estudiantes: " + total
                + " | Sistema de Gestión Académica 20973",
                font);

        footer.setAlignment(Element.ALIGN_RIGHT);
        footer.setSpacingBefore(PdfStyle.FOOTER_SPACING_BEFORE);

        return footer;
    }
}
