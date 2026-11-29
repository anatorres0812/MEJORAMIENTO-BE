package pe.edu.vallegrande.vgmsgestionacademica.util;

import org.springframework.web.multipart.MultipartFile;
import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentRequestDto;

import java.io.IOException;
import java.util.List;

/**
 * Facade for student file operations. Delegates parsing and generation
 * to specialized single-responsibility classes:
 * <ul>
 *   <li>{@link StudentExcelParser}    &rarr; Excel import parsing</li>
 *   <li>{@link StudentCsvParser}      &rarr; CSV import parsing</li>
 *   <li>{@link StudentExcelGenerator} &rarr; Excel export generation</li>
 *   <li>{@link StudentPdfGenerator}   &rarr; PDF export generation</li>
 * </ul>
 */
public final class StudentFileUtil {

    private static final String[] IMPORT_HEADERS = {
            "studentCode", "documentType", "documentNumber",
            "firstName", "lastName", "birthDate", "gender",
            "guardianName", "guardianPhone", "guardianRelation",
            "educationLevel", "gradoId", "seccionId"
    };

    private static final String[] EXPORT_HEADERS = {
            "ID", "Codigo", "Tipo Doc.", "Nro. Documento", "Nombres", "Apellidos",
            "Fec. Nacimiento", "Genero", "Nombre Apoderado", "Telefono Apoderado",
            "Relacion Apoderado", "Nivel Educativo", "ID Grado", "Grado",
            "ID Seccion", "Seccion", "Estado"
    };

    private StudentFileUtil() { }

    public static List<StudentRequestDto> parseExcel(MultipartFile file) throws IOException {
        return StudentExcelParser.parse(file);
    }

    public static List<StudentRequestDto> parseCsv(MultipartFile file) throws IOException {
        return StudentCsvParser.parse(file);
    }

    public static byte[] generateExcel(String[] headers, List<String[]> rows, String title)
            throws IOException {
        return StudentExcelGenerator.generate(headers, rows, title);
    }

    public static byte[] generatePdf(String[] headers, List<String[]> rows, String title)
            throws com.lowagie.text.DocumentException {
        return StudentPdfGenerator.generate(headers, rows, title);
    }

    public static String[] getImportHeaders() { return IMPORT_HEADERS; }
    public static String[] getExportHeaders() { return EXPORT_HEADERS; }
}
