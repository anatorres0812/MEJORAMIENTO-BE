
package pe.edu.vallegrande.vgmsgestionacademica.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.vallegrande.vgmsgestionacademica.dto.classroom.ClassroomRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.model.Classroom;
import pe.edu.vallegrande.vgmsgestionacademica.model.Grade;
import pe.edu.vallegrande.vgmsgestionacademica.model.Section;
import pe.edu.vallegrande.vgmsgestionacademica.repository.ClassroomRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.GradeRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.EnrollmentRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.TeacherRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.SectionRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.ClassroomService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class ClassroomServiceImpl implements ClassroomService {

    private static final int DEFAULT_CAPACITY = 30;

    private final ClassroomRepository repository;
    private final GradeRepository gradeRepository;
    private final SectionRepository sectionRepository;
    private final TeacherRepository teacherRepository;
    private final EnrollmentRepository enrollmentRepository;

    // LISTAR TODAS LAS AULAS
    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> findAll(String level, Integer year) {

        return repository.findAll()
                .stream()
                .filter(classroom ->
                        level == null || level.isBlank()
                        || classroom.getEducationLevel()
                        .equalsIgnoreCase(level.trim())
                )
                .filter(classroom ->
                        year == null
                        || year.equals(classroom.getAcademicYear())
                )
                .map(this::toMap)
                .toList();
    }

    // BUSCAR AULA POR ID
    @Override
    @Transactional(readOnly = true)
    public Optional<Map<String, Object>> findById(Long id) {
        return repository.findById(id)
                .map(this::toMap);
    }

    // REGISTRAR AULA
    @Override
    public Map<String, Object> create(ClassroomRequestDto dto) {

        Classroom classroom = fromDTO(dto);

        if (repository.existsByCode(classroom.getCode())) {
            throw new IllegalStateException(
                    "Ya existe un aula con el código " + classroom.getCode()
            );
        }

        if (repository.existsByGrade_IdAndSection_IdAndAcademicYear(
                classroom.getGrade().getId(),
                classroom.getSection().getId(),
                classroom.getAcademicYear()
        )) {
            throw new IllegalStateException(
                    "Ya existe un aula para ese grado, sección y año académico."
            );
        }

        Classroom saved = repository.save(classroom);

        return toMap(saved);
    }

    // ACTUALIZAR AULA
    @Override
    public Optional<Map<String, Object>> update(
            Long id,
            ClassroomRequestDto dto
    ) {

        return repository.findById(id).map(existing -> {

            Classroom updated = fromDTO(dto);

            if (repository.existsByCodeAndIdNot(
                    updated.getCode(), id
            )) {
                throw new IllegalStateException(
                        "El código ya está utilizado por otra aula."
                );
            }

            if (repository.existsByGrade_IdAndSection_IdAndAcademicYearAndIdNot(
                    updated.getGrade().getId(),
                    updated.getSection().getId(),
                    updated.getAcademicYear(),
                    id
            )) {
                throw new IllegalStateException(
                        "Ya existe otra aula para ese grado, sección y año académico."
                );
            }

            updated.setId(id);

            return toMap(repository.save(updated));
        });
    }

    // ELIMINAR AULA DEFINITIVAMENTE
    @Override
    public Optional<Map<String, Object>> delete(Long id) {

        return repository.findById(id).map(classroom -> {

            Map<String, Object> result = toMap(classroom);

            repository.delete(classroom);

            return result;
        });
    }

    // NO SE UTILIZA RESTAURACIÓN PORQUE NO EXISTE ESTADO
    @Override
    @Transactional(readOnly = true)
    public Optional<Map<String, Object>> restore(Long id) {
        return Optional.empty();
    }

    // NO EXISTEN AULAS ELIMINADAS LÓGICAMENTE
    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> findDeleted() {
        return List.of();
    }

    // CONVERTIR DTO A ENTIDAD
    private Classroom fromDTO(ClassroomRequestDto dto) {

        if (dto.getCode() == null || dto.getCode().isBlank()) {
            throw new IllegalArgumentException(
                    "El código del aula es obligatorio."
            );
        }

        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del aula es obligatorio."
            );
        }

        if (dto.getAcademicYear() == null || dto.getAcademicYear() < 2000) {
            throw new IllegalArgumentException(
                    "El año académico no es válido."
            );
        }

        if (dto.getCapacity() != null && dto.getCapacity() < 1) {
            throw new IllegalArgumentException(
                    "La capacidad debe ser mayor que cero."
            );
        }

        if (dto.getGradeId() == null || dto.getSectionId() == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar un grado y una sección."
            );
        }

        Grade grade = gradeRepository.findById(dto.getGradeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Grado no encontrado: " + dto.getGradeId()
                ));

        Section section = sectionRepository.findById(dto.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sección no encontrada: " + dto.getSectionId()
                ));

        if (section.getGrade() == null
                || !section.getGrade().getId().equals(grade.getId())) {
            throw new IllegalArgumentException(
                    "La sección seleccionada no pertenece al grado indicado."
            );
        }

        String sectionName = section.getName()
                .trim()
                .toUpperCase()
                .replace("SECCIÓN", "")
                .replace("SECCION", "")
                .trim();

        if (!sectionName.equals("A") && !sectionName.equals("B")) {
            throw new IllegalArgumentException(
                    "Solo se permiten las secciones A y B."
            );
        }

        String level = grade.getLevel().trim().toUpperCase();

        if (dto.getEducationLevel() != null
                && !dto.getEducationLevel().isBlank()
                && !level.equals(
                        dto.getEducationLevel().trim().toUpperCase()
                )) {
            throw new IllegalArgumentException(
                    "El nivel educativo no coincide con el grado seleccionado."
            );
        }

        Classroom classroom = new Classroom();

        classroom.setCode(dto.getCode().trim().toUpperCase());
        classroom.setName(dto.getName().trim());
        classroom.setEducationLevel(level);
        classroom.setGrade(grade);
        classroom.setSection(section);
        classroom.setAcademicYear(dto.getAcademicYear());

        classroom.setCapacity(
                dto.getCapacity() != null
                        ? dto.getCapacity()
                        : DEFAULT_CAPACITY
        );

        if (dto.getTeacherId() != null) {

            classroom.setTeacher(
                    teacherRepository.findById(dto.getTeacherId())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Profesor no encontrado: "
                                            + dto.getTeacherId()
                            ))
            );

        } else {
            classroom.setTeacher(null);
        }

        return classroom;
    }

    // CONVERTIR ENTIDAD A RESPUESTA JSON
    private Map<String, Object> toMap(Classroom classroom) {

        long enrolledCount = 0L;

        if (classroom.getGrade() != null
                && classroom.getSection() != null
                && classroom.getAcademicYear() != null) {

            enrolledCount = enrollmentRepository
                    .countBySection_Grade_IdAndSection_IdAndSection_AcademicPeriod_AcademicYearAndStatusNot(
                            classroom.getGrade().getId(),
                            classroom.getSection().getId(),
                            classroom.getAcademicYear(),
                            "ELIMINADO"
                    );
        }

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("id", classroom.getId());
        result.put("code", classroom.getCode());
        result.put("name", classroom.getName());
        result.put("educationLevel", classroom.getEducationLevel());

        result.put(
                "gradoId",
                classroom.getGrade() != null
                        ? classroom.getGrade().getId()
                        : null
        );

        result.put(
                "gradeName",
                classroom.getGrade() != null
                        ? classroom.getGrade().getName()
                        : ""
        );

        result.put(
                "seccionId",
                classroom.getSection() != null
                        ? classroom.getSection().getId()
                        : null
        );

        result.put(
                "sectionName",
                classroom.getSection() != null
                        ? classroom.getSection().getName()
                        : ""
        );

        result.put("academicYear", classroom.getAcademicYear());
        result.put("capacity", classroom.getCapacity());

        result.put(
                "profesorId",
                classroom.getTeacher() != null
                        ? classroom.getTeacher().getId()
                        : null
        );

        result.put(
                "teacherName",
                classroom.getTeacher() != null
                        ? classroom.getTeacher().getFirstName()
                            + " " + classroom.getTeacher().getLastName()
                        : ""
        );

        result.put(
                "teacherSpecialty",
                classroom.getTeacher() != null
                        ? classroom.getTeacher().getSpecialty()
                        : ""
        );

        result.put("totalEnrolled", enrolledCount);

        return result;
    }
}
