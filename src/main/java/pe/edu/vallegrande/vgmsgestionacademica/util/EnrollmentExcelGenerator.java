
package pe.edu.vallegrande.vgmsgestionacademica.util;

import org.apache.poi.ss.usermodel.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public final class EnrollmentExcelGenerator {

    private static final String TEMPLATE =
            "/plantillas/Plantilla_Matriculas.xlsx";

    private static final int FIRST_DATA_ROW    = 11;
    private static final int TEMPLATE_DATA_ROWS = 33;
    private static final int COLUMNS            = 5;
    // Row index of the prototype row used to copy styles for overflow rows.
    private static final int PROTOTYPE_ROW      = 43;
    // Rows at index >= this are shifted down when extra rows are needed.
    private static final int SHIFT_BOUNDARY     = 44;

    private EnrollmentExcelGenerator() {}

    public static byte[] generate(
            String[] headers,
            List<String[]> rows,
            String sheetName) throws IOException {

        if (rows == null) {
            throw new IOException("La lista de matrículas es nula.");
        }

        return ExcelTemplateLoader.generate(
                EnrollmentExcelGenerator.class,
                TEMPLATE,
                "Matriculas",
                (workbook, sheet) -> {
                    setCellValue(sheet, 3, 2, LocalDate.now().toString());
                    writeSummary(sheet, rows);
                    expandRowsIfNeeded(sheet, rows.size());
                    writeDataRows(sheet, rows);
                });
    }

    /** Shifts existing rows down when the data exceeds the template capacity. */
    private static void expandRowsIfNeeded(Sheet sheet, int dataSize) {
        int extraRows = Math.max(0, dataSize - TEMPLATE_DATA_ROWS);
        if (extraRows > 0) {
            int lastRow = sheet.getLastRowNum();
            if (lastRow >= SHIFT_BOUNDARY) {
                sheet.shiftRows(SHIFT_BOUNDARY, lastRow, extraRows, true, false);
            }
        }
    }

    private static void writeDataRows(Sheet sheet, List<String[]> rows) {
        Row prototype = sheet.getRow(PROTOTYPE_ROW);
        for (int rowOffset = 0; rowOffset < rows.size(); rowOffset++) {
            int rowIndex = FIRST_DATA_ROW + rowOffset;
            Row row = sheet.getRow(rowIndex);
            if (row == null) row = sheet.createRow(rowIndex);
            if (rowOffset >= TEMPLATE_DATA_ROWS && prototype != null) copyRowStyle(prototype, row);
            writeDataCells(row, rows.get(rowOffset));
        }
    }

    private static void writeDataCells(Row row, String[] rowData) {
        String[] values = {
                value(rowData, 0),
                value(rowData, 1),
                value(rowData, 9),
                value(rowData, 14),
                value(rowData, 15)
        };
        for (int col = 0; col < COLUMNS; col++) {
            setCellValue(row, col, values[col]);
        }
    }

    private static void setCellValue(
            Sheet sheet, int rowIndex, int colIndex, Object value) {

        Row row = sheet.getRow(rowIndex);

        if (row == null) {
            row = sheet.createRow(rowIndex);
        }

        setCellValue(row, colIndex, value);
    }

    private static void setCellValue(
            Row row, int colIndex, Object value) {

        Cell cell = row.getCell(colIndex);

        if (cell == null) {
            cell = row.createCell(colIndex);
        }

        if (value instanceof Number number) {
            cell.setCellValue(number.doubleValue());
        } else {
            cell.setCellValue(value != null ? value.toString() : "");
        }
    }

    private static void writeSummary(Sheet sheet, List<String[]> rows) {
        int active = 0;
        int inactive = 0;
        for (String[] rowData : rows) {
            String status = value(rowData, 15);
            if ("ENROLLED".equalsIgnoreCase(status) || "ACTIVE".equalsIgnoreCase(status)) {
                active++;
            } else {
                inactive++;
            }
        }
        setCellValue(sheet, 7, 0, active);
        setCellValue(sheet, 7, 2, inactive);
        setCellValue(sheet, 7, 4, rows.size());
    }

    private static void copyRowStyle(Row source, Row target) {
        target.setHeight(source.getHeight());

        for (int col = 0; col < COLUMNS; col++) {
            Cell original = source.getCell(col);
            Cell destination = target.getCell(col);

            if (destination == null) {
                destination = target.createCell(col);
            }

            if (original != null) {
                destination.setCellStyle(original.getCellStyle());
            }
        }
    }

    private static String value(String[] rowData, int index) {
        return rowData != null && index >= 0
                && index < rowData.length && rowData[index] != null
                ? rowData[index].trim()
                : "";
    }
}
