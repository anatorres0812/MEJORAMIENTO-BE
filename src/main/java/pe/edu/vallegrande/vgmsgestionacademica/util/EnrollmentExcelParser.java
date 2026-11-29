package pe.edu.vallegrande.vgmsgestionacademica.util;

import org.apache.poi.ss.usermodel.Row;

import org.springframework.web.multipart.MultipartFile;
import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentRequestDto;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Parses enrollment import files in Excel (.xlsx) format.
 *
 * <p>Reads a workbook, treats the first row as a header, and maps each
 * subsequent data row to an {@link EnrollmentRequestDto}. Column headers are
 * matched flexibly through {@link #HEADER_ALIASES} so that files with Spanish
 * or English header names can both be imported without manual renaming. Header
 * text is lowercased and stripped of non-alphanumeric characters before lookup,
 * which also absorbs accents, extra spaces, and punctuation differences.</p>
 *
 * <p>Cell reading and header normalization are handled by {@link ExcelCellReader}
 * so this class contains only the enrollment-specific field mapping.</p>
 *
 * <p>Expected columns (order-independent):
 * studentId, educationLevel, gradeId, sectionId, periodId, academicYear,
 * enrollmentDate (yyyy-MM-dd, optional — defaults to today), status,
 * guardianDni, guardianFirstName, guardianLastName, guardianRelationship,
 * guardianPhone.</p>
 */
public class EnrollmentExcelParser {

    /**
     * Maps every recognized header variant to its canonical field name.
     * Each field lists both the Spanish headers produced by this system's own
     * exports and the English headers expected in externally supplied files,
     * so both sources can be imported through the same endpoint.
     */
    private static final Map<String, String> HEADER_ALIASES;
    static {
        Map<String, String> m = new HashMap<>();
        m.put("estudianteid",         "studentId");
        m.put("idestudiante",         "studentId");
        m.put("studentid",            "studentId");

        m.put("niveleducativo",       "educationLevel");
        m.put("nivel",                "educationLevel");
        m.put("educationlevel",       "educationLevel");

        m.put("gradoid",              "gradeId");
        m.put("idgrado",              "gradeId");
        m.put("grado",                "gradeId");
        m.put("gradeid",              "gradeId");

        m.put("seccionid",            "sectionId");
        m.put("idseccion",            "sectionId");
        m.put("seccion",              "sectionId");
        m.put("sectionid",            "sectionId");

        m.put("periodoid",            "periodId");
        m.put("idperiodo",            "periodId");
        m.put("periodo",              "periodId");
        m.put("periodid",             "periodId");

        m.put("anioacademico",        "academicYear");
        m.put("anio",                 "academicYear");
        m.put("year",                 "academicYear");
        m.put("academicyear",         "academicYear");

        m.put("fechamatricula",       "enrollmentDate");
        m.put("fecha",                "enrollmentDate");
        m.put("enrollmentdate",       "enrollmentDate");

        m.put("estado",               "status");
        m.put("status",               "status");

        m.put("dniapoderado",         "guardianDni");
        m.put("guardiandni",          "guardianDni");

        m.put("nombresapoderado",     "guardianFirstName");
        m.put("guardianfirstname",    "guardianFirstName");

        m.put("apellidosapoderado",   "guardianLastName");
        m.put("guardianlastname",     "guardianLastName");

        m.put("parentescoapoderado",  "guardianRelationship");
        m.put("relacionapoderado",    "guardianRelationship");
        m.put("guardianrelationship", "guardianRelationship");

        m.put("telefonoapoderado",    "guardianPhone");
        m.put("telefono",             "guardianPhone");
        m.put("guardianphone",        "guardianPhone");
        HEADER_ALIASES = Collections.unmodifiableMap(m);
    }

    private EnrollmentExcelParser() { }

    public static List<EnrollmentRequestDto> parse(MultipartFile file) throws IOException {
        return ExcelCellReader.parseRows(file, HEADER_ALIASES, EnrollmentExcelParser::mapRow);
    }

    private static EnrollmentRequestDto mapRow(Row row, Map<String, Integer> colIdx) {
        EnrollmentRequestDto dto = new EnrollmentRequestDto();
        dto.setStudentId(          ExcelCellReader.getCellLong(row,   ExcelCellReader.idx(colIdx, "studentId")));
        dto.setEducationLevel(     ExcelCellReader.getCellString(row, ExcelCellReader.idx(colIdx, "educationLevel")));
        dto.setGradeId(            ExcelCellReader.getCellLong(row,   ExcelCellReader.idx(colIdx, "gradeId")));
        dto.setSectionId(          ExcelCellReader.getCellLong(row,   ExcelCellReader.idx(colIdx, "sectionId")));
        dto.setPeriodId(           ExcelCellReader.getCellLong(row,   ExcelCellReader.idx(colIdx, "periodId")));
        dto.setAcademicYear(       ExcelCellReader.getCellInt(row,    ExcelCellReader.idx(colIdx, "academicYear")));
        dto.setEnrollmentDate(     ExcelCellReader.getCellString(row, ExcelCellReader.idx(colIdx, "enrollmentDate")));
        dto.setStatus(             ExcelCellReader.getCellString(row, ExcelCellReader.idx(colIdx, "status")));
        dto.setGuardianDni(        ExcelCellReader.getCellString(row, ExcelCellReader.idx(colIdx, "guardianDni")));
        dto.setGuardianFirstName(  ExcelCellReader.getCellString(row, ExcelCellReader.idx(colIdx, "guardianFirstName")));
        dto.setGuardianLastName(   ExcelCellReader.getCellString(row, ExcelCellReader.idx(colIdx, "guardianLastName")));
        dto.setGuardianRelationship(ExcelCellReader.getCellString(row, ExcelCellReader.idx(colIdx, "guardianRelationship")));
        dto.setGuardianPhone(      ExcelCellReader.getCellString(row, ExcelCellReader.idx(colIdx, "guardianPhone")));
        return dto;
    }
}
