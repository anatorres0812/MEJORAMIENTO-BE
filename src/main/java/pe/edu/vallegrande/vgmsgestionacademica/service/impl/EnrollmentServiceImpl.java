
package pe.edu.vallegrande.vgmsgestionacademica.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.model.Enrollment;
import pe.edu.vallegrande.vgmsgestionacademica.model.Student;
import pe.edu.vallegrande.vgmsgestionacademica.model.Section;
import pe.edu.vallegrande.vgmsgestionacademica.model.Grade;
import pe.edu.vallegrande.vgmsgestionacademica.model.Period;
import pe.edu.vallegrande.vgmsgestionacademica.repository.EnrollmentRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.StudentRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.SectionRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.EnrollmentService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private static final String PENDIENTE = "PENDIENTE";
    private static final String MATRICULADO = "MATRICULADO";
    private static final String TRASLADADO = "TRASLADADO";
    private static final String RETIRADO = "RETIRADO";
    private static final String ELIMINADO = "ELIMINADO";

    private final EnrollmentRepository repository;
    private final StudentRepository studentRepository;
    private final SectionRepository sectionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentDto> findAllActive() {
        return repository.findAll().stream()
                .filter(e -> !isDeleted(e.getStatus()))
                .map(EnrollmentDto::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentDto> findByPeriod(Long periodId) {
        return repository.findAll().stream()
                .filter(e -> !isDeleted(e.getStatus()))
                .filter(e -> e.getAcademicPeriod() != null)
                .filter(e -> periodId.equals(e.getAcademicPeriod().getId()))
                .map(EnrollmentDto::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentDto> findByStudent(Long studentId) {
        return repository.findByStudent_Id(studentId).stream()
                .filter(e -> !isDeleted(e.getStatus()))
                .map(EnrollmentDto::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentDto> findByYear(Integer year) {
        return repository.findAll().stream()
                .filter(e -> !isDeleted(e.getStatus()))
                .filter(e -> year.equals(e.getAcademicYear()))
                .map(EnrollmentDto::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EnrollmentDto> findById(Long id) {
        return repository.findById(id).map(EnrollmentDto::from);
    }

    @Override
    public EnrollmentDto save(EnrollmentRequestDto request) {

        validateRequest(request);

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Estudiante no encontrado: " + request.getStudentId()
                ));

        Section section = sectionRepository.findById(request.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sección no encontrada: " + request.getSectionId()
                ));

        Grade grade = section.getGrade();
        Period period = section.getAcademicPeriod();

        validateSectionAcademicData(request, grade, period);

        Integer year = period.getAcademicYear();
        String status = normalizeStatus(request.getStatus());

        Optional<Enrollment> existing = repository
                .findByStudent_Id(student.getId())
                .stream()
                .filter(e -> !isDeleted(e.getStatus()))
                .filter(e -> year.equals(e.getAcademicYear()))
                .findFirst();

        if (existing.isPresent()) {

            if (!TRASLADADO.equals(status)) {
                throw new IllegalStateException(
                        "El estudiante ya tiene una matrícula en el año académico "
                                + year
                                + ". Seleccione TRASLADADO para cambiar de sección."
                );
            }

            Enrollment current = existing.get();

            current.setStudent(student);
            current.setSection(section);
            current.setGrade(grade);
            current.setAcademicPeriod(period);
            current.setAcademicYear(year);
            current.setEnrollmentDate(parseDate(request.getEnrollmentDate()));
            current.setStatus(TRASLADADO);

            return EnrollmentDto.from(repository.save(current));
        }

        if (TRASLADADO.equals(status)) {
            throw new IllegalStateException(
                    "No existe una matrícula anterior para realizar el traslado."
            );
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setSection(section);
        enrollment.setGrade(grade);
        enrollment.setAcademicPeriod(period);
        enrollment.setAcademicYear(year);
        enrollment.setEnrollmentDate(parseDate(request.getEnrollmentDate()));
        enrollment.setStatus(status);

        return EnrollmentDto.from(repository.save(enrollment));
    }

    @Override
    public Optional<EnrollmentDto> update(
            Long id,
            EnrollmentRequestDto request) {

        return repository.findById(id).map(current -> {

            if (isDeleted(current.getStatus())) {
                throw new IllegalStateException(
                        "No se puede actualizar una matrícula eliminada."
                );
            }

            if (request.getStudentId() != null) {
                Student student = studentRepository.findById(
                        request.getStudentId()
                ).orElseThrow(() -> new ResourceNotFoundException(
                        "Estudiante no encontrado: " + request.getStudentId()
                ));
                current.setStudent(student);
            }

            if (request.getSectionId() != null) {
                Section section = sectionRepository.findById(
                        request.getSectionId()
                ).orElseThrow(() -> new ResourceNotFoundException(
                        "Sección no encontrada: " + request.getSectionId()
                ));
                current.setSection(section);
            }

            Section section = current.getSection();
            Grade grade = section.getGrade();
            Period period = section.getAcademicPeriod();

            validateSectionAcademicData(request, grade, period);

            current.setGrade(grade);
            current.setAcademicPeriod(period);
            current.setAcademicYear(period.getAcademicYear());

            boolean duplicate = repository.findByStudent_Id(
                            current.getStudent().getId()
                    ).stream()
                    .filter(e -> !isDeleted(e.getStatus()))
                    .filter(e -> !e.getId().equals(current.getId()))
                    .anyMatch(e -> current.getAcademicYear()
                            .equals(e.getAcademicYear()));

            if (duplicate) {
                throw new IllegalStateException(
                        "El estudiante ya tiene otra matrícula en ese año académico."
                );
            }

            if (request.getEnrollmentDate() != null
                    && !request.getEnrollmentDate().isBlank()) {
                current.setEnrollmentDate(
                        parseDate(request.getEnrollmentDate())
                );
            }

            if (request.getStatus() != null
                    && !request.getStatus().isBlank()) {
                current.setStatus(normalizeStatus(request.getStatus()));
            }

            return EnrollmentDto.from(repository.save(current));
        });
    }

    @Override
    public Optional<EnrollmentDto> delete(Long id) {
        return repository.findById(id).map(enrollment -> {
            if (isDeleted(enrollment.getStatus())) {
                throw new IllegalStateException(
                        "La matrícula ya está eliminada."
                );
            }

            enrollment.setStatus(ELIMINADO);
            return EnrollmentDto.from(repository.save(enrollment));
        });
    }

    @Override
    public Optional<EnrollmentDto> restore(Long id) {
        return repository.findById(id).map(enrollment -> {

            if (!isDeleted(enrollment.getStatus())) {
                throw new IllegalStateException(
                        "La matrícula no está eliminada."
                );
            }

            Section section = enrollment.getSection();

            if (enrollment.getStudent() == null
                    || section == null
                    || section.getGrade() == null
                    || section.getAcademicPeriod() == null) {
                throw new IllegalStateException(
                        "Faltan datos para restaurar la matrícula."
                );
            }

            Period period = section.getAcademicPeriod();

            enrollment.setGrade(section.getGrade());
            enrollment.setAcademicPeriod(period);
            enrollment.setAcademicYear(period.getAcademicYear());

            boolean duplicate = repository.findByStudent_Id(
                            enrollment.getStudent().getId()
                    ).stream()
                    .filter(e -> !isDeleted(e.getStatus()))
                    .filter(e -> !e.getId().equals(enrollment.getId()))
                    .anyMatch(e -> enrollment.getAcademicYear()
                            .equals(e.getAcademicYear()));

            if (duplicate) {
                throw new IllegalStateException(
                        "No se puede restaurar: el estudiante ya tiene otra matrícula en ese año."
                );
            }

            enrollment.setStatus(MATRICULADO);
            return EnrollmentDto.from(repository.save(enrollment));
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentDto> findAllDeleted() {
        return repository.findAll().stream()
                .filter(e -> isDeleted(e.getStatus()))
                .map(EnrollmentDto::from)
                .toList();
    }

    private void validateRequest(EnrollmentRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException(
                    "Los datos de matrícula son obligatorios."
            );
        }
        if (request.getStudentId() == null) {
            throw new IllegalArgumentException("Debe seleccionar un estudiante.");
        }
        if (request.getSectionId() == null) {
            throw new IllegalArgumentException("Debe seleccionar una sección.");
        }
        if (request.getGradeId() == null) {
            throw new IllegalArgumentException("Debe seleccionar un grado.");
        }
        if (request.getPeriodId() == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un periodo académico."
            );
        }
        if (request.getAcademicYear() == null) {
            throw new IllegalArgumentException("Debe indicar el año académico.");
        }
    }

    private void validateSectionAcademicData(
            EnrollmentRequestDto request,
            Grade grade,
            Period period) {

        if (grade == null || period == null) {
            throw new IllegalStateException(
                    "La sección no tiene grado o periodo académico asignado."
            );
        }

        if (request.getGradeId() != null
                && !grade.getId().equals(request.getGradeId())) {
            throw new IllegalArgumentException(
                    "El grado enviado no corresponde a la sección seleccionada."
            );
        }

        if (request.getPeriodId() != null
                && !period.getId().equals(request.getPeriodId())) {
            throw new IllegalArgumentException(
                    "El periodo enviado no corresponde a la sección seleccionada."
            );
        }

        if (period.getAcademicYear() == null) {
            throw new IllegalStateException(
                    "El periodo académico no tiene año registrado."
            );
        }

        if (request.getAcademicYear() != null
                && !period.getAcademicYear().equals(request.getAcademicYear())) {
            throw new IllegalArgumentException(
                    "El año académico no corresponde al periodo seleccionado."
            );
        }
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return MATRICULADO;
        }

        String normalized = status.trim().toUpperCase();

        return switch (normalized) {
            case PENDIENTE, MATRICULADO, TRASLADADO, RETIRADO, ELIMINADO ->
                    normalized;
            default -> throw new IllegalArgumentException(
                    "Estado de matrícula no válido: " + status
            );
        };
    }

    private boolean isDeleted(String status) {
        return status != null
                && (ELIMINADO.equalsIgnoreCase(status.trim())
                || "DELETED".equalsIgnoreCase(status.trim()));
    }

    private LocalDate parseDate(String date) {
        if (date == null || date.isBlank()) {
            return LocalDate.now();
        }

        try {
            return LocalDate.parse(date.trim());
        } catch (Exception ex) {
            throw new IllegalArgumentException(
                    "La fecha debe tener formato yyyy-MM-dd."
            );
        }
    }
}
