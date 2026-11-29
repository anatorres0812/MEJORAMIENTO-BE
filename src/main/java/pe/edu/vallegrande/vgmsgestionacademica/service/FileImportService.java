package pe.edu.vallegrande.vgmsgestionacademica.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * Selects and delegates to the appropriate parser (Excel or CSV)
 * based on the uploaded file's extension.
 *
 * <p>Accepts two parser strategies so callers are not tied to a specific
 * domain type; the actual parsing is performed by format-specific utilities
 * in the {@code util} package.</p>
 */
public interface FileImportService {

    @FunctionalInterface
    interface ExcelParser<T> {
        List<T> parse(MultipartFile file) throws IOException;
    }

    @FunctionalInterface
    interface CsvParser<T> {
        List<T> parse(MultipartFile file) throws IOException;
    }

    /**
     * Parses the uploaded file by delegating to {@code xlsxParser} or
     * {@code csvParser} based on the file extension.
     *
     * @param file        uploaded multipart file
     * @param xlsxParser  called when the file name ends in {@code .xlsx}
     * @param csvParser   called when the file name ends in {@code .csv}
     * @return parsed rows
     * @throws IllegalArgumentException if the extension is neither .xlsx nor .csv
     */
    <T> List<T> parse(MultipartFile file, ExcelParser<T> xlsxParser, CsvParser<T> csvParser);
}
