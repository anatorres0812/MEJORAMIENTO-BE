package pe.edu.vallegrande.vgmsgestionacademica.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Optional;

/**
 * Stateless date helpers shared by all service implementations.
 *
 * The multi-format parser covers the date variants that appear in imported
 * Excel and CSV files (ISO, Latin slash/dash, and US-order slash formats).
 * Centralising the format array here prevents the same list from being
 * duplicated in each importer that needs flexible date parsing.
 */
public final class DateUtil {

    // Canonical output format used throughout the system.
    public static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    /**
     * All accepted import date formats, tried in order.
     * The ISO format is first because it is the most common and fastest to match.
     * The remaining variants cover the patterns that appear in spreadsheets
     * exported by common Peruvian administrative tools.
     */
    public static final DateTimeFormatter[] IMPORT_DATE_FORMATS = {
        DateTimeFormatter.ISO_LOCAL_DATE,          // yyyy-MM-dd  (canonical)
        DateTimeFormatter.ofPattern("dd/MM/yyyy"), // 15/08/2005
        DateTimeFormatter.ofPattern("dd-MM-yyyy"), // 15-08-2005
        DateTimeFormatter.ofPattern("M/d/yyyy"),   // 8/15/2005
        DateTimeFormatter.ofPattern("d/M/yyyy")    // 15/8/2005
    };

    private DateUtil() {}

    /** Formats a LocalDate to the canonical ISO string (yyyy-MM-dd). */
    public static String format(LocalDate date) {
        if (date == null) return null;
        return date.format(ISO);
    }

    /**
     * Parses a date string by trying each format in {@link #IMPORT_DATE_FORMATS}.
     * Returns null for blank input.
     *
     * @throws IllegalArgumentException if the string matches none of the known formats
     */
    public static LocalDate parseFlexible(String date) {
        if (date == null || date.isBlank()) return null;
        String trimmed = date.trim();
        Optional<LocalDate> parsed = Arrays.stream(IMPORT_DATE_FORMATS)
                .map(fmt -> {
                    try { return LocalDate.parse(trimmed, fmt); }
                    catch (java.time.format.DateTimeParseException e) { return null; }
                })
                .filter(d -> d != null)
                .findFirst();
        return parsed.orElseThrow(() -> new IllegalArgumentException(
                "Unrecognised date format: '" + date + "'. Use yyyy-MM-dd (e.g. 2025-03-15)."));
    }

    /**
     * Parses a date string and returns the ISO string representation.
     * Convenience wrapper over {@link #parseFlexible} for callers that
     * need a String rather than a LocalDate.
     */
    public static String parseToString(String date) {
        LocalDate parsed = parseFlexible(date);
        return parsed != null ? parsed.toString() : null;
    }
}
