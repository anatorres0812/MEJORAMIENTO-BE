package pe.edu.vallegrande.vgmsgestionacademica.util;

import org.springframework.web.multipart.MultipartFile;
import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentRequestDto;

import java.io.IOException;
import java.util.List;

/**
 * Facade for enrollment file operations. Delegates parsing and generation
 * to specialized single-responsibility classes:
 * - EnrollmentExcelParser    -> Excel import parsing
 * - EnrollmentCsvParser      -> CSV import parsing
 * - EnrollmentExcelGenerator -> Excel export generation
 * - EnrollmentPdfGenerator   -> PDF export generation
 */
public final class EnrollmentFileUtil {

    private static final String[] IMPORT_HEADERS = {
            "studentId", "educationLevel", "gradeId", "sectionId", "periodId",
            "academicYear", "enrollmentDate", "status",
            "guardianDni", "guardianFirstName", "guardianLastName",
            "guardianRelationship", "guardianPhone"
    };

    private static final String[] EXPORT_HEADERS = {
            "ID", "Estudiante ID", "Codigo", "Nombres", "Apellidos", "DNI Estudiante",
            "Nivel Educativo", "Grado ID", "Grado", "Seccion ID", "Seccion",
            "Periodo ID", "Periodo", "Anio Academico", "Fecha Matricula", "Estado",
            "DNI Apoderado", "Nombres Apoderado", "Apellidos Apoderado",
            "Parentesco Apoderado", "Telefono Apoderado"
    };

    private EnrollmentFileUtil() { }

    public static List<EnrollmentRequestDto> parseExcel(MultipartFile file) throws IOException {
        return EnrollmentExcelParser.parse(file);
    }

    public static List<EnrollmentRequestDto> parseCsv(MultipartFile file) throws IOException {
        return EnrollmentCsvParser.parse(file);
    }

    public static byte[] generateExcel(String[] headers, List<String[]> rows, String title)
            throws IOException {
        return EnrollmentExcelGenerator.generate(headers, rows, title);
    }

    public static byte[] generatePdf(String[] headers, List<String[]> rows, String title)
            throws com.lowagie.text.DocumentException {
        return EnrollmentPdfGenerator.generate(headers, rows, title);
    }

    public static String[] getImportHeaders()  { return IMPORT_HEADERS; }
    public static String[] getExportHeaders()  { return EXPORT_HEADERS; }
}
