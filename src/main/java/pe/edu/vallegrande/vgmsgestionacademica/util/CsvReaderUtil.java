package pe.edu.vallegrande.vgmsgestionacademica.util;

import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.BiFunction;

/**
 * Shared CSV parsing infrastructure used by every entity CSV parser.
 * Owns the file-open → header-read → row-loop → error-wrap cycle so
 * individual parsers only supply the per-row mapping function.
 */
public final class CsvReaderUtil {

    private CsvReaderUtil() {}

    /**
     * Opens the CSV file, reads and indexes the header row, then calls
     * {@code mapper} for each non-empty data row and collects the results.
     *
     * @param file   the uploaded file; must not be null or empty
     * @param mapper converts one raw line and the column-index map to a DTO
     * @return list of mapped DTOs in file order
     * @throws IOException if the file cannot be read or the CSV is malformed
     */
    public static <T> List<T> parse(
            MultipartFile file,
            BiFunction<String[], Map<String, Integer>, T> mapper) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IOException("El archivo CSV está vacío.");
        }

        List<T> result = new ArrayList<>();

        try (CSVReader reader = new CSVReaderBuilder(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))
                .withCSVParser(new CSVParserBuilder().withSeparator(',').build())
                .build()) {

            String[] header = reader.readNext();
            if (header == null) return result;

            Map<String, Integer> indexes = buildIndexMap(header);

            String[] line;
            while ((line = reader.readNext()) != null) {
                if (!isBlankRow(line)) {
                    result.add(mapper.apply(line, indexes));
                }
            }

        } catch (CsvValidationException e) {
            throw new IOException("Formato CSV inválido: " + e.getMessage(), e);
        }

        return result;
    }

    /** Builds a normalised column-name → index map from the header row. */
    public static Map<String, Integer> buildIndexMap(String[] header) {
        Map<String, Integer> indexes = new HashMap<>();
        for (int colIndex = 0; colIndex < header.length; colIndex++) {
            indexes.put(normalizeKey(header[colIndex]), colIndex);
        }
        return indexes;
    }

    /** Reads a string cell; returns {@code null} for absent or blank values. */
    public static String getString(String[] line, Map<String, Integer> indexes, String key) {
        Integer index = indexes.get(normalizeKey(key));
        if (index == null || index >= line.length) return null;
        String value = line[index].trim();
        return value.isEmpty() ? null : value;
    }

    /** Reads a Long cell; throws {@link IllegalArgumentException} for non-numeric values. */
    public static Long getLong(String[] line, Map<String, Integer> indexes, String key) {
        String value = getString(line, indexes, key);
        if (value == null) return null;
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Valor inválido en columna " + key + ": " + value, e);
        }
    }

    /** Reads an Integer cell via {@link #getLong}. */
    public static Integer getInteger(String[] line, Map<String, Integer> indexes, String key) {
        Long value = getLong(line, indexes, key);
        return value == null ? null : Math.toIntExact(value);
    }

    /**
     * Strips the BOM, trims whitespace and lowercases a column name so
     * header matching is case- and punctuation-insensitive.
     */
    public static String normalizeKey(String value) {
        return value.replace("\uFEFF", "")
                .trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }

    private static boolean isBlankRow(String[] line) {
        return Arrays.stream(line).allMatch(cell -> cell == null || cell.isBlank());
    }
}
