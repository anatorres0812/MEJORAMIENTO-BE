
package pe.edu.vallegrande.vgmsgestionacademica.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.vallegrande.vgmsgestionacademica.dto.classroom.SectionRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.model.Classroom;
import pe.edu.vallegrande.vgmsgestionacademica.model.Grade;
import pe.edu.vallegrande.vgmsgestionacademica.model.Period;
import pe.edu.vallegrande.vgmsgestionacademica.model.Section;
import pe.edu.vallegrande.vgmsgestionacademica.repository.ClassroomRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.GradeRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.PeriodRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.SectionRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.SectionService;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class SectionServiceImpl implements SectionService {

    private final SectionRepository repository;
    private final GradeRepository gradeRepo;
    private final PeriodRepository periodRepo;
    private final ClassroomRepository classroomRepo;

    @Override
    @Transactional(readOnly = true)
    public List<Section> findAll() {
        return repository.findAll().stream()
                .filter(section ->
                        !EntityStatus.DELETED.equals(section.getStatus()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Section> findAllActive() {
        return repository.findByStatus(EntityStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Section> findByGrade(Long gradeId) {
        return repository.findByGrade_IdAndStatus(
                gradeId,
                EntityStatus.ACTIVE
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Section> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Section save(SectionRequestDto request) {

        validarSolicitud(request);

        Grade grade = gradeRepo.findById(request.getGradeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Grado no encontrado: " + request.getGradeId()
                ));

        String nombre = request.getName()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (nombre.startsWith("SECCIÓN ")) {
            nombre = nombre.substring("SECCIÓN ".length()).trim();
        } else if (nombre.startsWith("SECCION ")) {
            nombre = nombre.substring("SECCION ".length()).trim();
        }

        if (!nombre.equals("A") && !nombre.equals("B")) {
            throw new IllegalArgumentException(
                    "Solo se permiten las secciones A y B."
            );
        }

        Optional<Section> existente =
                repository.findByGrade_IdAndNameAndStatus(
                        grade.getId(),
                        nombre,
                        EntityStatus.ACTIVE
                );

        if (existente.isPresent()) {
            Section section = existente.get();
            asegurarAula(section);
            return section;
        }

        Period period = obtenerPeriodoActivo();

        Section section = new Section();
        section.setName(nombre);
        section.setGrade(grade);
        section.setAcademicPeriod(period);
        section.setCapacity(
                request.getCapacity() != null
                        ? request.getCapacity()
                        : 30
        );
        section.setShift(
                request.getShift() != null
                        ? normalizarTurno(request.getShift())
                        : "MANANA"
        );
        section.setStatus(EntityStatus.ACTIVE);
        section.setClassroomId(null);

        section = repository.saveAndFlush(section);

        Classroom classroom = crearAula(section, period);

        section.setClassroomId(classroom.getId());

        return repository.save(section);
    }

    private Period obtenerPeriodoActivo() {

        return periodRepo.findAll().stream()
                .filter(period -> period.getStatus() != null)
                .filter(period -> {
                    String status = period.getStatus()
                            .trim()
                            .toUpperCase(Locale.ROOT);

                    return status.equals("ACTIVE")
                            || status.equals("ACTIVO");
                })
                .max((a, b) ->
                        Integer.compare(
                                a.getAcademicYear(),
                                b.getAcademicYear()
                        )
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un período académico activo. "
                                + "Registra o activa un período antes de crear secciones."
                ));
    }

    private Classroom crearAula(Section section, Period period) {

        Long gradeId = section.getGrade().getId();
        Long sectionId = section.getId();
        Integer year = period.getAcademicYear();

        Optional<Classroom> existente =
                classroomRepo.findFirstByGrade_IdAndSection_IdAndAcademicYear(
                        gradeId,
                        sectionId,
                        year
                );

        if (existente.isPresent()) {
            return existente.get();
        }

        String letra = section.getName()
                .trim()
                .toUpperCase(Locale.ROOT);

        String code = "G" + gradeId + "-" + letra + "-" + year;

        if (classroomRepo.existsByCode(code)) {
            throw new IllegalStateException(
                    "Ya existe un aula con el código: " + code
            );
        }

        String nivel = section.getGrade().getLevel();

        if (nivel == null || nivel.isBlank()) {
            throw new IllegalStateException(
                    "El grado no tiene un nivel educativo asignado."
            );
        }

        Classroom classroom = Classroom.builder()
                .code(code)
                .name(
                        "Aula " + section.getGrade().getName()
                                + " - Sección " + letra
                )
                .educationLevel(nivel.toUpperCase(Locale.ROOT))
                .grade(section.getGrade())
                .section(section)
                .academicYear(year)
                .capacity(section.getCapacity())
                .build();

        return classroomRepo.save(classroom);
    }

    private void asegurarAula(Section section) {

        if (section.getClassroomId() != null
                && classroomRepo.existsById(section.getClassroomId())) {
            return;
        }

        Period period = section.getAcademicPeriod();

        if (period == null) {
            period = obtenerPeriodoActivo();
            section.setAcademicPeriod(period);
        }

        Classroom classroom = crearAula(section, period);

        section.setClassroomId(classroom.getId());

        repository.save(section);
    }

    @Override
    public Optional<Section> update(
            Long id,
            SectionRequestDto request
    ) {
        validarSolicitud(request);

        return repository.findById(id).map(section -> {

            applyRequest(section, request);

            if (section.getClassroomId() != null) {
                classroomRepo.findById(section.getClassroomId())
                        .ifPresent(classroom -> {
                            classroom.setCapacity(section.getCapacity());
                            classroomRepo.save(classroom);
                        });
            }

            return repository.save(section);
        });
    }

    private void applyRequest(
            Section section,
            SectionRequestDto request
    ) {

        section.setName(request.getName().trim());

        if (request.getCapacity() != null) {
            section.setCapacity(request.getCapacity());
        }

        if (request.getShift() != null) {
            section.setShift(normalizarTurno(request.getShift()));
        }

        if (request.getStatus() != null) {
            section.setStatus(request.getStatus());
        }

        if (request.getGradeId() != null) {

            Grade grade = gradeRepo.findById(request.getGradeId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Grado no encontrado: " + request.getGradeId()
                    ));

            section.setGrade(grade);
        }
    }

    @Override
    public Optional<Section> delete(Long id) {
        return repository.findById(id).map(section -> {
            section.setStatus(EntityStatus.DELETED);
            return repository.save(section);
        });
    }

    @Override
    public Optional<Section> restore(Long id) {
        return repository.findById(id).map(section -> {
            section.setStatus(EntityStatus.ACTIVE);
            asegurarAula(section);
            return repository.save(section);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<Section> findAllDeleted() {
        return repository.findByStatus(EntityStatus.DELETED);
    }

    private void validarSolicitud(SectionRequestDto request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "La solicitud no puede estar vacía."
            );
        }

        if (request.getName() == null ||
                request.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la sección es obligatorio."
            );
        }

        if (request.getGradeId() == null) {
            throw new IllegalArgumentException(
                    "El identificador del grado es obligatorio."
            );
        }

        if (request.getCapacity() != null &&
                request.getCapacity() <= 0) {
            throw new IllegalArgumentException(
                    "La capacidad debe ser mayor que cero."
            );
        }
    }

    private String normalizarTurno(String turno) {

        String valor = turno.trim().toUpperCase(Locale.ROOT);

        if (valor.equals("MAÑANA")) {
            return "MANANA";
        }

        if (valor.equals("TARDE")) {
            return "TARDE";
        }

        if (valor.equals("NOCHE")) {
            return "NOCHE";
        }

        throw new IllegalArgumentException(
                "Turno no válido: " + turno
        );
    }
}
