package pe.edu.vallegrande.vgmsgestionacademica.util;

import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Generic import loop that owns the row-iteration, error collection, and
 * summary-building pattern shared by every bulk-import operation.
 *
 * <p>Callers supply the parsed list of records and a row processor that throws
 * on validation or persistence failure. The runner catches expected rejections
 * per row, records the row number and message, and continues to the next row so
 * a single bad row never aborts the whole file.</p>
 *
 * <p>Only the two exception types that represent deliberate row-level rejections
 * are caught here:</p>
 * <ul>
 *   <li>{@link IllegalArgumentException} — validation failures (duplicate code,
 *       missing required field, format error).</li>
 *   <li>{@link ResourceNotFoundException} — a referenced FK (grade, section, period)
 *       does not exist in the database.</li>
 * </ul>
 *
 * <p>Any other throwable indicates an unexpected infrastructure or programming
 * fault (e.g. {@link NullPointerException}, a JDBC failure). Those are wrapped
 * in an {@link IllegalStateException} that includes the row number and the
 * original cause so the caller or a global handler receives full context instead
 * of a silent discard.</p>
 *
 * <p>Row numbers in error messages are 1-based with row 1 treated as the
 * header, so data rows start at 2 — matching what spreadsheet editors show.</p>
 */
public final class ImportRunner {

    private ImportRunner() {}

    /**
     * Runs the import loop over {@code records}.
     *
     * @param records   parsed rows from the uploaded file
     * @param processor called once per row; should throw to signal a rejection
     * @return a summary with counts and per-row error messages
     * @throws IllegalStateException if an unexpected exception occurs on any row
     */
    public static <T> ImportResult run(List<T> records, BiConsumer<Integer, T> processor) {
        int imported = 0;
        int rejected = 0;
        List<String> errors = new ArrayList<>();

        for (int rowIndex = 0; rowIndex < records.size(); rowIndex++) {
            int rowNumber = rowIndex + 2; // row 1 is the header
            try {
                processor.accept(rowNumber, records.get(rowIndex));
                imported++;
            } catch (IllegalArgumentException | ResourceNotFoundException ex) {
                rejected++;
                errors.add("Fila " + rowNumber + ": " + ex.getMessage());
            } catch (Exception ex) {
                throw new IllegalStateException(
                        "Error inesperado en fila " + rowNumber + " durante la importación: "
                        + ex.getMessage(), ex);
            }
        }
        return new ImportResult(records.size(), imported, rejected, errors);
    }

    /** Immutable value object returned by {@link #run}. */
    public record ImportResult(int totalRead, int imported, int rejected, List<String> errors) {}
}
