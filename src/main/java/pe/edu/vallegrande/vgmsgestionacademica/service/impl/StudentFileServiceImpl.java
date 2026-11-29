
package pe.edu.vallegrande.vgmsgestionacademica.service.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentImportResultDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.DuplicateRecordException;
import pe.edu.vallegrande.vgmsgestionacademica.exception.FileProcessingException;
import pe.edu.vallegrande.vgmsgestionacademica.model.Student;
import pe.edu.vallegrande.vgmsgestionacademica.repository.GradeRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.SectionRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.StudentRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.FileImportService;
import pe.edu.vallegrande.vgmsgestionacademica.service.StudentFileService;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;
import pe.edu.vallegrande.vgmsgestionacademica.util.ImportRunner;
import pe.edu.vallegrande.vgmsgestionacademica.util.PersonValidator;
import pe.edu.vallegrande.vgmsgestionacademica.util.StudentFileUtil;
import pe.edu.vallegrande.vgmsgestionacademica.util.StudentMapper;

/**
 * Handles student file operations, including bulk import,
 * template generation, Excel export, and PDF export.
 *
 * This service is independent of StudentService to avoid
 * circular dependencies and maintain separation of concerns.
 */
@Service
@Transactional
public class StudentFileServiceImpl implements StudentFileService {

    // Example values used in the import template.
    private static final String TEMPLATE_STUDENT_CODE = "EST-001";
    private static final String TEMPLATE_DOCUMENT_TYPE = "DNI";
    private static final String TEMPLATE_DOCUMENT_NUMBER = "75432198";
    private static final String TEMPLATE_FIRST_NAME = "Juan Carlos";
    private static final String TEMPLATE_LAST_NAME = "Quispe Torres";
    private static final String TEMPLATE_BIRTH_DATE = "2005-08-15";
    private static final String TEMPLATE_GENDER = "M";
    private static final String TEMPLATE_GUARDIAN_NAME = "María Torres";
    private static final String TEMPLATE_GUARDIAN_PHONE = "987654321";
    private static final String TEMPLATE_GUARDIAN_REL = "MADRE";
    private static final String TEMPLATE_GRADE_ID = "2";
    private static final String TEMPLATE_SECTION_ID = "1";

    private final StudentRepository studentRepository;
    private final GradeRepository gradeRepository;
    private final SectionRepository sectionRepository;
    private final FileImportService fileImportService;

    public StudentFileServiceImpl(
            StudentRepository studentRepository,
            GradeRepository gradeRepository,
            SectionRepository sectionRepository,
            FileImportService fileImportService) {

        this.studentRepository = studentRepository;
        this.gradeRepository = gradeRepository;
        this.sectionRepository = sectionRepository;
        this.fileImportService = fileImportService;
    }

    // Student import

    @Override
    public StudentImportResultDto importFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "El archivo de importación está vacío o no fue proporcionado.");
        }

        List<StudentRequestDto> records = fileImportService.parse(
                file,
                StudentFileUtil::parseExcel,
                StudentFileUtil::parseCsv);

        List<String> processedInBatch = new ArrayList<>();

        ImportRunner.ImportResult result = ImportRunner.run(
                records,
                (rowNumber, req) -> processStudentRow(req, processedInBatch));

        return StudentImportResultDto.builder()
                .totalRead(result.totalRead())
                .imported(result.imported())
                .rejected(result.rejected())
                .errors(result.errors())
                .build();
    }

    private void processStudentRow(
            StudentRequestDto req,
            List<String> processed) {

        validateRequiredImportFields(req);

        String docNumber = req.getDocumentNumber().trim();

        if (processed.contains(docNumber)) {
            throw new DuplicateRecordException(
                    "Duplicado en el archivo: número de documento '"
                            + docNumber + "' aparece más de una vez.");
        }

        if (studentRepository.findByDocumentNumber(docNumber).isPresent()) {
            throw new DuplicateRecordException(
                    "Ya existe un estudiante con número de documento '"
                            + docNumber + "' en la base de datos.");
        }

        String code = req.getStudentCode().trim();

        if (studentRepository.existsByStudentCode(code)) {
            throw new DuplicateRecordException(
                    "El código de estudiante '" + code
                            + "' ya está registrado.");
        }

        Student student = new Student();

        StudentMapper.applyRequest(
                student,
                req,
                gradeRepository,
                sectionRepository);

        validateData(student);

        student.setStatus(EntityStatus.ACTIVE);

        studentRepository.save(student);

        processed.add(docNumber);
    }

    private void validateRequiredImportFields(StudentRequestDto req) {

        if (req == null) {
            throw new IllegalArgumentException(
                    "El registro del estudiante no puede estar vacío.");
        }

        List<String> missing = new ArrayList<>();

        if (!StringUtils.hasText(req.getStudentCode())) {
            missing.add("studentCode");
        }
        if (!StringUtils.hasText(req.getFirstName())) {
            missing.add("firstName");
        }
        if (!StringUtils.hasText(req.getLastName())) {
            missing.add("lastName");
        }
        if (!StringUtils.hasText(req.getDocumentType())) {
            missing.add("documentType");
        }
        if (!StringUtils.hasText(req.getDocumentNumber())) {
            missing.add("documentNumber");
        }

        if (!missing.isEmpty()) {
            throw new IllegalArgumentException(
                    "Campos obligatorios faltantes: " + String.join(", ", missing));
        }
    }

    // Import template

    @Override
    public byte[] generateImportTemplate() {

        try {
            return StudentFileUtil.generateExcel(
                    StudentFileUtil.getImportHeaders(),
                    Collections.singletonList(new String[]{
                            TEMPLATE_STUDENT_CODE,
                            TEMPLATE_DOCUMENT_TYPE,
                            TEMPLATE_DOCUMENT_NUMBER,
                            TEMPLATE_FIRST_NAME,
                            TEMPLATE_LAST_NAME,
                            TEMPLATE_BIRTH_DATE,
                            TEMPLATE_GENDER,
                            TEMPLATE_GUARDIAN_NAME,
                            TEMPLATE_GUARDIAN_PHONE,
                            TEMPLATE_GUARDIAN_REL,
                            EntityStatus.LEVEL_PRIMARY,
                            TEMPLATE_GRADE_ID,
                            TEMPLATE_SECTION_ID
                    }),
                    "Plantilla");

        } catch (IOException e) {
            throw new FileProcessingException(
                    "Failed to generate student import template: "
                            + e.getMessage(),
                    e);
        }
    }

    // Excel export

    @Override
    @Transactional(readOnly = true)
    public byte[] exportExcel() {

        List<StudentDto> students = getActiveStudents();

        List<String[]> rows = studentsToRows(students);

        try {
            return StudentFileUtil.generateExcel(
                    StudentFileUtil.getExportHeaders(),
                    rows,
                    "Estudiantes");

        } catch (IOException e) {
            throw new FileProcessingException(
                    "Failed to generate student Excel export: "
                            + e.getMessage(),
                    e);
        }
    }

    // PDF export

    @Override
    @Transactional(readOnly = true)
    public byte[] exportPdf() {

        List<StudentDto> students = getActiveStudents();

        List<String[]> rows = studentsToRows(students);

        try {
            return StudentFileUtil.generatePdf(
                    StudentFileUtil.getExportHeaders(),
                    rows,
                    "Listado de Estudiantes - Gestión Académica "
                            + EntityStatus.INSTITUTION_CODE);

        } catch (com.lowagie.text.DocumentException e) {
            throw new FileProcessingException(
                    "Failed to generate student PDF export: "
                            + e.getMessage(),
                    e);
        }
    }

    private List<StudentDto> getActiveStudents() {

        return studentRepository.findAll()
                .stream()
                .filter(student ->
                        !EntityStatus.DELETED.equals(student.getStatus()))
                .map(StudentDto::from)
                .toList();
    }

    private List<String[]> studentsToRows(List<StudentDto> students) {

        List<String[]> rows = new ArrayList<>();

        for (StudentDto student : students) {
            rows.add(toRow(student));
        }

        return rows;
    }

    private String[] toRow(StudentDto s) {

        return new String[]{
                nullSafe(s.getId()),
                nullSafe(s.getStudentCode()),
                nullSafe(s.getDocumentType()),
                nullSafe(s.getDocumentNumber()),
                nullSafe(s.getFirstName()),
                nullSafe(s.getLastName()),
                nullSafe(s.getBirthDate()),
                nullSafe(s.getGender()),
                nullSafe(s.getGuardianName()),
                nullSafe(s.getGuardianPhone()),
                nullSafe(s.getGuardianRelation()),
                nullSafe(s.getEducationLevel()),
                nullSafe(s.getGradeId()),
                nullSafe(s.getGradeName()),
                nullSafe(s.getSectionId()),
                nullSafe(s.getSectionName()),
                nullSafe(s.getStatus())
        };
    }

    private String nullSafe(Object value) {
        return value != null ? value.toString() : "";
    }

    // Student validation

    private void validateData(Student student) {
        PersonValidator.validateStudentFields(student);
    }
}
