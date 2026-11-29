package pe.edu.vallegrande.vgmsgestionacademica.util;

import org.springframework.web.multipart.MultipartFile;
import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentRequestDto;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public final class EnrollmentCsvParser {

    private EnrollmentCsvParser() {}

    public static List<EnrollmentRequestDto> parse(MultipartFile file) throws IOException {
        return CsvReaderUtil.parse(file, EnrollmentCsvParser::mapLine);
    }

    private static EnrollmentRequestDto mapLine(String[] line, Map<String, Integer> indexes) {
        EnrollmentRequestDto dto = new EnrollmentRequestDto();
        dto.setStudentId(CsvReaderUtil.getLong(line, indexes, "studentId"));
        dto.setEducationLevel(CsvReaderUtil.getString(line, indexes, "educationLevel"));
        dto.setGradeId(CsvReaderUtil.getLong(line, indexes, "gradoId"));
        dto.setSectionId(CsvReaderUtil.getLong(line, indexes, "seccionId"));
        dto.setPeriodId(CsvReaderUtil.getLong(line, indexes, "periodoId"));
        dto.setAcademicYear(CsvReaderUtil.getInteger(line, indexes, "academicYear"));
        dto.setEnrollmentDate(CsvReaderUtil.getString(line, indexes, "enrollmentDate"));
        dto.setStatus(CsvReaderUtil.getString(line, indexes, "status"));
        dto.setGuardianDni(CsvReaderUtil.getString(line, indexes, "guardianDni"));
        dto.setGuardianFirstName(CsvReaderUtil.getString(line, indexes, "guardianFirstName"));
        dto.setGuardianLastName(CsvReaderUtil.getString(line, indexes, "guardianLastName"));
        dto.setGuardianRelationship(CsvReaderUtil.getString(line, indexes, "guardianRelationship"));
        dto.setGuardianPhone(CsvReaderUtil.getString(line, indexes, "guardianPhone"));
        return dto;
    }
}
