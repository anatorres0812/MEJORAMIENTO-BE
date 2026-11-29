package pe.edu.vallegrande.vgmsgestionacademica.util;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * Shared Excel cell utilities used by all Excel parsers in this project.
 *
 * <p>Both {@link StudentExcelParser} and {@link EnrollmentExcelParser} need the
 * same three operations: normalize a header row into a column-index map, resolve
 * a canonical field name to its column position, and read a typed value from a
 * cell. Centralising them here prevents the two parsers from diverging over time
 * and means any fix (e.g. to date handling or formula evaluation) applies to all
 * import paths at once.</p>
 *
 * <p>The workbook iteration loop (open workbook → read header → skip empty rows →
 * call mapper) is also identical in every parser; {@link #parseRows} extracts that
 * flow so each parser only supplies its alias map and its row-to-DTO function.</p>
 */
public final class ExcelCellReader {

    private ExcelCellReader() { }

    /**
     * Opens the uploaded workbook, reads the first sheet, builds the column-index
     * map from the header row using {@code aliases}, and calls {@code rowMapper}
     * for every non-empty data row.
     *
     * <p>This eliminates the boilerplate loop that was duplicated in
     * {@link StudentExcelParser} and {@link EnrollmentExcelParser}; each parser
     * only needs to supply its own alias map and DTO-mapping function.</p>
     *
     * @param file      uploaded Excel file (.xlsx)
     * @param aliases   header variant → canonical field name map
     * @param rowMapper maps (row, columnIndex) to a DTO instance
     * @return list of mapped DTOs, in row order
     */
    public static <T> List<T> parseRows(MultipartFile file,
                                        Map<String, String> aliases,
                                        BiFunction<Row, Map<String, Integer>, T> rowMapper)
            throws IOException {
        List<T> result = new ArrayList<>();
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();
            if (!rowIterator.hasNext()) return result;
            Map<String, Integer> colIdx = buildColumnIndex(rowIterator.next(), aliases);
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                if (isRowEmpty(row)) continue;
                result.add(rowMapper.apply(row, colIdx));
            }
        }
        return result;
    }

    /**
     * Builds a map from normalized header text (and its canonical alias) to
     * column index. Raw header text is lowercased and stripped of non-alphanumeric
     * characters so that accents, spaces, and punctuation differences are absorbed.
     * If a raw name has an entry in {@code aliases}, the canonical name is also
     * stored so callers can look up by either form.
     *
     * @param header  the first row of the workbook sheet
     * @param aliases maps normalized raw header variants to canonical field names
     * @return mutable map from normalized name to zero-based column index
     */
    public static Map<String, Integer> buildColumnIndex(Row header, Map<String, String> aliases) {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i <= header.getLastCellNum(); i++) {
            Cell cell = header.getCell(i);
            if (cell == null) continue;
            String raw = normalize(cell.getStringCellValue());
            map.put(raw, i);
            String canonical = aliases.get(raw);
            if (canonical != null) {
                map.put(normalize(canonical), i);
            }
        }
        return map;
    }

    /**
     * Returns the column index for {@code key}, or {@code -1} if not found.
     * The key is normalized before lookup so callers may pass the canonical
     * field name in its original casing.
     */
    public static int idx(Map<String, Integer> map, String key) {
        Integer i = map.get(normalize(key));
        return i != null ? i : -1;
    }

    /** Returns {@code true} when every cell in {@code row} is null, blank, or empty. */
    public static boolean isRowEmpty(Row row) {
        if (row == null) return true;
        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String val = getValue(cell);
                if (val != null && !val.isBlank()) return false;
            }
        }
        return true;
    }

    /**
     * Reads the cell at {@code col} as a trimmed String, or {@code null} when
     * the column is absent ({@code col < 0}), the cell is missing, or its value
     * is blank.
     */
    public static String getCellString(Row row, int col) {
        if (col < 0) return null;
        Cell cell = row.getCell(col);
        if (cell == null) return null;
        String val = getValue(cell);
        return (val == null || val.isBlank()) ? null : val.trim();
    }

    /**
     * Reads the cell at {@code col} as a {@code Long}, or {@code null} when
     * absent or blank. Throws {@link IllegalArgumentException} if the cell
     * contains a non-numeric string so the caller can surface a row-level error.
     */
    public static Long getCellLong(Row row, int col) {
        if (col < 0) return null;
        Cell cell = row.getCell(col);
        if (cell == null) return null;
        try {
            if (cell.getCellType() == CellType.NUMERIC)
                return (long) cell.getNumericCellValue();
            String val = getValue(cell);
            if (val == null || val.isBlank()) return null;
            return Long.parseLong(val.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Column " + col + " must be an integer but contains: '"
                    + getValue(cell) + "'.");
        }
    }

    /**
     * Reads the cell at {@code col} as an {@code Integer} by delegating to
     * {@link #getCellLong(Row, int)} and narrowing the result.
     */
    public static Integer getCellInt(Row row, int col) {
        Long v = getCellLong(row, col);
        return v != null ? v.intValue() : null;
    }

    /**
     * Extracts a String representation from any supported cell type.
     * Dates are formatted as {@code yyyy-MM-dd}; whole-number doubles drop
     * the decimal part; formulas are evaluated as string first, then numeric.
     */
    public static String getValue(Cell cell) {
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell))
                    yield cell.getLocalDateTimeCellValue().toLocalDate().toString();
                double d = cell.getNumericCellValue();
                yield (d == Math.floor(d)) ? String.valueOf((long) d) : String.valueOf(d);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try { yield cell.getStringCellValue(); }
                catch (IllegalStateException ex) {
                    // Cell formula evaluates to a numeric result, not a string.
                    yield String.valueOf(cell.getNumericCellValue());
                }
            }
            default -> null;
        };
    }

    // ── Internal ─────────────────────────────────────────────────────────────

    /** Lowercases and strips non-alphanumeric characters to absorb accents and spacing variants. */
    private static String normalize(String text) {
        return text.trim().toLowerCase().replaceAll("[^a-z0-9]", "");
    }
}
