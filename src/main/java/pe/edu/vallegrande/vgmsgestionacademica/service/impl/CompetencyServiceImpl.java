
package pe.edu.vallegrande.vgmsgestionacademica.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.vallegrande.vgmsgestionacademica.dto.competency.CompetencyDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.competency.CompetencyRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.model.Competency;
import pe.edu.vallegrande.vgmsgestionacademica.model.Course;
import pe.edu.vallegrande.vgmsgestionacademica.repository.CompetencyRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.CourseRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.CompetencyService;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class CompetencyServiceImpl implements CompetencyService {

    private final CompetencyRepository repository;
    private final CourseRepository courseRepo;

    @Override
    @Transactional(readOnly = true)
    public List<CompetencyDto> findAll() {
        return repository.findAll().stream()
                .filter(c -> !EntityStatus.DELETED.equals(c.getStatus()))
                .map(CompetencyDto::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompetencyDto> findAllActive() {
        return repository.findByStatus(EntityStatus.ACTIVE).stream()
                .map(CompetencyDto::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompetencyDto> findByCourse(Long courseId) {
        return repository.findByCourse_Id(courseId).stream()
                .filter(c -> EntityStatus.ACTIVE.equals(c.getStatus()))
                .map(CompetencyDto::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompetencyDto> findByLevel(String level) {
        String normalized = normalizeLevel(level);

        return repository.findByLevel(normalized).stream()
                .filter(c -> EntityStatus.ACTIVE.equals(c.getStatus()))
                .map(CompetencyDto::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompetencyDto> findByCourseAndLevel(
            Long courseId,
            String level) {

        String normalized = normalizeLevel(level);

        return repository.findByCourse_IdAndLevel(courseId, normalized)
                .stream()
                .filter(c -> EntityStatus.ACTIVE.equals(c.getStatus()))
                .map(CompetencyDto::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CompetencyDto> findById(Long id) {
        return repository.findById(id)
                .map(CompetencyDto::from);
    }

    @Override
    public CompetencyDto save(CompetencyRequestDto request) {

        Competency competency = new Competency();

        applyRequest(competency, request);

        LocalDateTime now = LocalDateTime.now();

        competency.setStatus(EntityStatus.ACTIVE);
        competency.setCreatedAt(now);
        competency.setUpdatedAt(now);
        competency.setDeletedAt(null);
        competency.setRestoredAt(null);

        return CompetencyDto.from(repository.save(competency));
    }

    @Override
    public Optional<CompetencyDto> update(
            Long id,
            CompetencyRequestDto request) {

        return repository.findById(id).map(competency -> {

            if (EntityStatus.DELETED.equals(competency.getStatus())) {
                throw new IllegalStateException(
                        "No se puede actualizar una competencia eliminada."
                );
            }

            applyRequest(competency, request);
            competency.setUpdatedAt(LocalDateTime.now());

            return CompetencyDto.from(repository.save(competency));
        });
    }

    @Override
    public Optional<CompetencyDto> delete(Long id) {

        return repository.findById(id).map(competency -> {

            competency.setStatus(EntityStatus.DELETED);
            competency.setDeletedAt(LocalDateTime.now());
            competency.setUpdatedAt(LocalDateTime.now());

            return CompetencyDto.from(repository.save(competency));
        });
    }

    @Override
    public Optional<CompetencyDto> restore(Long id) {

        return repository.findById(id).map(competency -> {

            competency.setStatus(EntityStatus.ACTIVE);
            competency.setRestoredAt(LocalDateTime.now());
            competency.setUpdatedAt(LocalDateTime.now());

            return CompetencyDto.from(repository.save(competency));
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompetencyDto> findAllDeleted() {
        return repository.findByStatus(EntityStatus.DELETED).stream()
                .map(CompetencyDto::from)
                .toList();
    }

    private void applyRequest(
            Competency competency,
            CompetencyRequestDto request) {

        String level = normalizeLevel(request.getLevel());

        Course course = courseRepo.findById(request.getCourseId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Curso no encontrado: " + request.getCourseId()
                        )
                );

        if (!EntityStatus.ACTIVE.equals(course.getStatus())) {
            throw new IllegalArgumentException(
                    "No se puede asociar una competencia a un curso inactivo."
            );
        }

        if (course.getLevel() == null
                || !normalizeLevel(course.getLevel()).equals(level)) {
            throw new IllegalArgumentException(
                    "El nivel de la competencia debe coincidir con el nivel del curso."
            );
        }

        competency.setCode(request.getCode().trim());
        competency.setName(request.getName().trim());
        competency.setDescription(request.getDescription());
        competency.setLevel(level);
        competency.setCourse(course);
    }

    private String normalizeLevel(String level) {
        return level == null
                ? ""
                : level.trim().toUpperCase();
    }
}
