
package pe.edu.vallegrande.vgmsgestionacademica.util;

import org.apache.poi.ss.usermodel.Row;
import org.springframework.web.multipart.MultipartFile;

import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentRequestDto;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class StudentExcelParser {

    private static final Map<String, String> HEADER_ALIASES;

    static {
        Map<String, String> m = new HashMap<>();

        // Código del estudiante
        m.put("codigoestudiante", "studentCode");
        m.put("codigo", "studentCode");
        m.put("code", "studentCode");
        m.put("studentcode", "studentCode");

        // Documento del estudiante
        m.put("tipodocumento", "documentType");
        m.put("tipodoc", "documentType");
        m.put("documenttype", "documentType");

        m.put("numerodocumento", "documentNumber");
        m.put("nrodocumento", "documentNumber");
        m.put("documento", "documentNumber");
        m.put("dni", "documentNumber");
        m.put("documentnumber", "documentNumber");

        // Nombres y apellidos del estudiante
        m.put("nombres", "firstName");
        m.put("nombre", "firstName");
        m.put("firstname", "firstName");

        m.put("apellidos", "lastName");
        m.put("apellido", "lastName");
        m.put("lastname", "lastName");

        // Fecha de nacimiento y género
        m.put("fechanacimiento", "birthDate");
        m.put("fechadenacimiento", "birthDate");
        m.put("birthdate", "birthDate");

        m.put("genero", "gender");
        m.put("sexo", "gender");
        m.put("gender", "gender");

        // Tipo de documento del apoderado
        m.put("tipodocumentoapoderado", "guardianDocumentType");
        m.put("tipodocapoderado", "guardianDocumentType");
        m.put("guardiandocumenttype", "guardianDocumentType");

        // Número de documento del apoderado
        m.put("numerodocumentoapoderado", "guardianDocumentNumber");
        m.put("dniapoderado", "guardianDocumentNumber");
        m.put("documentoapoderado", "guardianDocumentNumber");
        m.put("guardiandocumentnumber", "guardianDocumentNumber");

        // Nombres del apoderado
        m.put("nombresapoderado", "guardianFirstName");
        m.put("nombreapoderado", "guardianFirstName");
        m.put("guardianfirstname", "guardianFirstName");

        // Apellidos del apoderado
        m.put("apellidosapoderado", "guardianLastName");
        m.put("apellidoapoderado", "guardianLastName");
        m.put("guardianlastname", "guardianLastName");

        // Teléfono del apoderado
        m.put("telefonoapoderado", "guardianPhone");
        m.put("telefonodeapoderado", "guardianPhone");
        m.put("telefono", "guardianPhone");
        m.put("guardianphone", "guardianPhone");

        // Correo del apoderado
        m.put("correoapoderado", "guardianEmail");
        m.put("emailapoderado", "guardianEmail");
        m.put("guardi anemail", "guardianEmail");
        m.put("guardianemail", "guardianEmail");

        // Parentesco
        m.put("parentesco", "guardianRelationship");
        m.put("relacionapoderado", "guardianRelationship");
        m.put("guardianrelationship", "guardianRelationship");

        // Nivel educativo
        m.put("niveleducativo", "educationLevel");
        m.put("nivel", "educationLevel");
        m.put("educationlevel", "educationLevel");

        // Grado, sección y periodo
        m.put("gradoid", "gradoId");
        m.put("idgrado", "gradoId");

        m.put("seccionid", "seccionId");
        m.put("idseccion", "seccionId");

        m.put("periodoid", "periodoId");
        m.put("idperiodo", "periodoId");

        HEADER_ALIASES = Collections.unmodifiableMap(m);
    }

    private StudentExcelParser() {
    }

    public static List<StudentRequestDto> parse(MultipartFile file)
            throws IOException {

        return ExcelCellReader.parseRows(
                file,
                HEADER_ALIASES,
                StudentExcelParser::mapRow
        );
    }

    private static StudentRequestDto mapRow(
            Row row,
            Map<String, Integer> colIdx) {

        StudentRequestDto dto = new StudentRequestDto();

        // Datos del estudiante
        dto.setStudentCode(read(row, colIdx, "studentCode"));
        dto.setDocumentType(read(row, colIdx, "documentType"));
        dto.setDocumentNumber(read(row, colIdx, "documentNumber"));
        dto.setFirstName(read(row, colIdx, "firstName"));
        dto.setLastName(read(row, colIdx, "lastName"));
        dto.setBirthDate(read(row, colIdx, "birthDate"));
        dto.setGender(read(row, colIdx, "gender"));

        // Datos del apoderado
        dto.setGuardianDocumentType(
                read(row, colIdx, "guardianDocumentType"));
        dto.setGuardianDocumentNumber(
                read(row, colIdx, "guardianDocumentNumber"));
        dto.setGuardianFirstName(
                read(row, colIdx, "guardianFirstName"));
        dto.setGuardianLastName(
                read(row, colIdx, "guardianLastName"));
        dto.setGuardianPhone(
                read(row, colIdx, "guardianPhone"));
        dto.setGuardianEmail(
                read(row, colIdx, "guardianEmail"));
        dto.setGuardianRelationship(
                read(row, colIdx, "guardianRelationship"));

        // Asignación académica
        dto.setEducationLevel(read(row, colIdx, "educationLevel"));

        dto.setGradeId(
                ExcelCellReader.getCellLong(
                        row,
                        ExcelCellReader.idx(colIdx, "gradoId")
                )
        );

        dto.setSectionId(
                ExcelCellReader.getCellLong(
                        row,
                        ExcelCellReader.idx(colIdx, "seccionId")
                )
        );

        dto.setPeriodId(
                ExcelCellReader.getCellLong(
                        row,
                        ExcelCellReader.idx(colIdx, "periodoId")
                )
        );

        return dto;
    }

    private static String read(
            Row row,
            Map<String, Integer> colIdx,
            String field) {

        return ExcelCellReader.getCellString(
                row,
                ExcelCellReader.idx(colIdx, field)
        );
    }
}
