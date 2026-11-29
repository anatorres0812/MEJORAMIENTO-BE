
package pe.edu.vallegrande.vgmsgestionacademica.util;

import org.springframework.web.multipart.MultipartFile;

import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentRequestDto;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public final class StudentCsvParser {

    private StudentCsvParser() {
    }

    public static List<StudentRequestDto> parse(MultipartFile file)
            throws IOException {

        return CsvReaderUtil.parse(file, StudentCsvParser::mapLine);
    }

    private static StudentRequestDto mapLine(
            String[] line,
            Map<String, Integer> indexes) {

        StudentRequestDto dto = new StudentRequestDto();

        // Datos del estudiante
        dto.setStudentCode(
                CsvReaderUtil.getString(line, indexes, "studentCode"));
        dto.setDocumentType(
                CsvReaderUtil.getString(line, indexes, "documentType"));
        dto.setDocumentNumber(
                CsvReaderUtil.getString(line, indexes, "documentNumber"));
        dto.setFirstName(
                CsvReaderUtil.getString(line, indexes, "firstName"));
        dto.setLastName(
                CsvReaderUtil.getString(line, indexes, "lastName"));
        dto.setBirthDate(
                CsvReaderUtil.getString(line, indexes, "birthDate"));
        dto.setGender(
                CsvReaderUtil.getString(line, indexes, "gender"));

        // Datos del apoderado
        dto.setGuardianDocumentType(
                CsvReaderUtil.getString(line, indexes, "guardianDocumentType"));
        dto.setGuardianDocumentNumber(
                CsvReaderUtil.getString(line, indexes, "guardianDocumentNumber"));
        dto.setGuardianFirstName(
                CsvReaderUtil.getString(line, indexes, "guardianFirstName"));
        dto.setGuardianLastName(
                CsvReaderUtil.getString(line, indexes, "guardianLastName"));
        dto.setGuardianPhone(
                CsvReaderUtil.getString(line, indexes, "guardianPhone"));
        dto.setGuardianEmail(
                CsvReaderUtil.getString(line, indexes, "guardianEmail"));
        dto.setGuardianRelationship(
                CsvReaderUtil.getString(line, indexes, "guardianRelationship"));

        // Asignación académica
        dto.setEducationLevel(
                CsvReaderUtil.getString(line, indexes, "educationLevel"));
        dto.setGradeId(
                CsvReaderUtil.getLong(line, indexes, "gradoId"));
        dto.setSectionId(
                CsvReaderUtil.getLong(line, indexes, "seccionId"));
        dto.setPeriodId(
                CsvReaderUtil.getLong(line, indexes, "periodoId"));

        return dto;
    }
}
