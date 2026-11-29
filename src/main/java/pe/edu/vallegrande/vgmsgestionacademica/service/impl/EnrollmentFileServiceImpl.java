
package pe.edu.vallegrande.vgmsgestionacademica.service.impl;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentImportResultDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentRequestDto;

import pe.edu.vallegrande.vgmsgestionacademica.exception.FileProcessingException;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;

import pe.edu.vallegrande.vgmsgestionacademica.model.Enrollment;
import pe.edu.vallegrande.vgmsgestionacademica.model.Student;
import pe.edu.vallegrande.vgmsgestionacademica.model.Section;

import pe.edu.vallegrande.vgmsgestionacademica.repository.EnrollmentRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.StudentRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.SectionRepository;

import pe.edu.vallegrande.vgmsgestionacademica.service.EnrollmentFileService;
import pe.edu.vallegrande.vgmsgestionacademica.service.EnrollmentService;
import pe.edu.vallegrande.vgmsgestionacademica.service.FileImportService;

import pe.edu.vallegrande.vgmsgestionacademica.util.EnrollmentFileUtil;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;
import pe.edu.vallegrande.vgmsgestionacademica.util.ImportRunner;
import pe.edu.vallegrande.vgmsgestionacademica.util.PersonValidator;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class EnrollmentFileServiceImpl implements EnrollmentFileService {

    private final EnrollmentRepository repository;
    private final StudentRepository studentRepo;
    private final SectionRepository sectionRepo;
    private final FileImportService fileImportService;
    private final EnrollmentService enrollmentService;

    // =====================================================
    // IMPORTAR ARCHIVO
    // =====================================================

    @Override
    public EnrollmentImportResultDto importFile(MultipartFile file) {

        List<EnrollmentRequestDto> records = fileImportService.parse(
                file,
                EnrollmentFileUtil::parseExcel,
                EnrollmentFileUtil::parseCsv
        );

        List<String> processedInBatch = new ArrayList<>();

        ImportRunner.ImportResult result = ImportRunner.run(
                records,
                (rowNumber, request) ->
                        processEnrollmentRow(request, processedInBatch)
        );

        return EnrollmentImportResultDto.builder()
                .totalRead(result.totalRead())
                .imported(result.imported())
                .rejected(result.rejected())
                .errors(result.errors())
                .build();
    }

    // =====================================================
    // GENERAR PLANTILLA
    // =====================================================

    @Override
    public byte[] generateImportTemplate() {

        try {
            return EnrollmentFileUtil.generateExcel(
                    EnrollmentFileUtil.getImportHeaders(),
                    Collections.singletonList(new String[]{
                            "5",
                            "2",
                            "2025-03-01",
                            EntityStatus.ENROLLED,
                            "00000001",
                            "Sample",
                            "Guardian",
                            "MADRE",
                            "900000001"
                    }),
                    "Plantilla"
            );

        } catch (IOException | com.lowagie.text.DocumentException e) {

            throw new FileProcessingException(
                    "Error al generar la plantilla: " + e.getMessage(),
                    e
            );
        }
    }

    // =====================================================
    // EXPORTAR EXCEL
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public byte[] exportExcel() {

        List<String[]> rows =
                enrollmentsToRows(enrollmentService.findAllActive());

        try {
            return EnrollmentFileUtil.generateExcel(
                    EnrollmentFileUtil.getExportHeaders(),
                    rows,
                    "Matriculas"
            );

        } catch (IOException e) {

            throw new FileProcessingException(
                    "Error al exportar matrículas a Excel: " + e.getMessage(),
                    e
            );
        }
    }

    // =====================================================
    // EXPORTAR PDF
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public byte[] exportPdf() {

        List<String[]> rows =
                enrollmentsToRows(enrollmentService.findAllActive());

        try {
            return EnrollmentFileUtil.generatePdf(
                    EnrollmentFileUtil.getExportHeaders(),
                    rows,
                    "Listado de Matriculas - Gestion Academica 20973"
            );

        } catch (com.lowagie.text.DocumentException e) {

            throw new FileProcessingException(
                    "Error al exportar matrículas a PDF: " + e.getMessage(),
                    e
            );
        }
    }

    // =====================================================
    // PROCESAR CADA FILA
    // =====================================================

    private void processEnrollmentRow(
            EnrollmentRequestDto request,
            List<String> processed
    ) {

        validateRequiredFields(request);

        Student student = studentRepo.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Estudiante no encontrado: " + request.getStudentId()
                ));

        Section section = sectionRepo.findById(request.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sección no encontrada: " + request.getSectionId()
                ));

        if (section.getAcademicPeriod() == null) {
            throw new IllegalArgumentException(
                    "La sección no tiene periodo académico asignado."
            );
        }

        Integer academicYear =
                section.getAcademicPeriod().getAcademicYear();

        String key = student.getId() + "-" + academicYear;

        if (processed.contains(key)) {
            throw new IllegalArgumentException(
                    "El estudiante está duplicado en el archivo para el año "
                            + academicYear
            );
        }

        validateDuplicate(student.getId(), academicYear);

        Enrollment enrollment = new Enrollment();

        enrollment.setStudent(student);
        enrollment.setSection(section);
        enrollment.setEnrollmentDate(parseDate(request.getEnrollmentDate()));

        enrollment.setStatus(
                request.getStatus() != null && !request.getStatus().isBlank()
                        ? request.getStatus().trim()
                        : EntityStatus.ENROLLED
        );

        repository.save(enrollment);

        processed.add(key);
    }

    // =====================================================
    // VALIDAR CAMPOS OBLIGATORIOS
    // =====================================================

    private void validateRequiredFields(EnrollmentRequestDto request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "La fila de matrícula está vacía."
            );
        }

        if (request.getStudentId() == null) {
            throw new IllegalArgumentException(
                    "El campo studentId es obligatorio."
            );
        }

        if (request.getSectionId() == null) {
            throw new IllegalArgumentException(
                    "El campo sectionId es obligatorio."
            );
        }

        if (request.getGuardianPhone() != null
                && !request.getGuardianPhone().isBlank()) {

            PersonValidator.validatePhone(request.getGuardianPhone());
        }
    }

    // =====================================================
    // VALIDAR MATRÍCULA DUPLICADA
    // =====================================================

    private void validateDuplicate(Long studentId, Integer academicYear) {

        boolean duplicate = repository.findByStudent_Id(studentId)
                .stream()
                .filter(e -> !EntityStatus.DELETED.equals(e.getStatus()))
                .filter(e -> e.getSection() != null)
                .filter(e -> e.getSection().getAcademicPeriod() != null)
                .anyMatch(e -> academicYear.equals(
                        e.getSection()
                                .getAcademicPeriod()
                                .getAcademicYear()
                ));

        if (duplicate) {
            throw new IllegalArgumentException(
                    "Ya existe una matrícula para el estudiante "
                            + studentId + " en el año " + academicYear
            );
        }
    }

    // =====================================================
    // CONVERTIR FECHA
    // =====================================================

    private LocalDate parseDate(String date) {

        if (date == null || date.isBlank()) {
            return LocalDate.now();
        }

        try {
            return LocalDate.parse(date.trim());

        } catch (Exception e) {

            throw new IllegalArgumentException(
                    "La fecha debe tener formato yyyy-MM-dd."
            );
        }
    }

    // =====================================================
    // CONVERTIR MATRÍCULAS A FILAS PARA EXPORTAR
    // =====================================================

    private List<String[]> enrollmentsToRows(List<EnrollmentDto> list) {

        List<String[]> rows = new ArrayList<>();

        for (EnrollmentDto dto : list) {

            rows.add(new String[]{
                    nullSafe(dto.getId()),
                    nullSafe(dto.getStudentId()),
                    nullSafe(dto.getStudentCode()),
                    nullSafe(dto.getStudentFirstName()),
                    nullSafe(dto.getStudentLastName()),
                    nullSafe(dto.getStudentDni()),
                    nullSafe(dto.getEducationLevel()),
                    nullSafe(dto.getGradeId()),
                    nullSafe(dto.getGradeName()),
                    nullSafe(dto.getSectionId()),
                    nullSafe(dto.getSectionName()),
                    nullSafe(dto.getPeriodId()),
                    nullSafe(dto.getPeriodName()),
                    nullSafe(dto.getAcademicYear()),
                    nullSafe(dto.getEnrollmentDate()),
                    nullSafe(dto.getStatus()),
                    nullSafe(dto.getGuardianDni()),
                    nullSafe(dto.getGuardianFirstName()),
                    nullSafe(dto.getGuardianLastName()),
                    nullSafe(dto.getGuardianRelationship()),
                    nullSafe(dto.getGuardianPhone())
            });
        }

        return rows;
    }

    // =====================================================
    // EVITAR VALORES NULL EN EXPORTACIÓN
    // =====================================================

    private String nullSafe(Object value) {

        return value != null ? value.toString() : "";
    }
}
