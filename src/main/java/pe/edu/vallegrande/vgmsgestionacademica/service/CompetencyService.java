package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.dto.competency.CompetencyDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.competency.CompetencyRequestDto;

import java.util.List;
import java.util.Optional;

/**
 * Competency lifecycle operations.
 * Competencies belong to a course and an education level; the service exposes
 * filtered queries by both dimensions to support the grade-book view.
 */
public interface CompetencyService {
    List<CompetencyDto> findAll();
    List<CompetencyDto> findAllActive();
    List<CompetencyDto> findByCourse(Long courseId);
    List<CompetencyDto> findByLevel(String level);
    List<CompetencyDto> findByCourseAndLevel(Long courseId, String level);
    Optional<CompetencyDto> findById(Long id);
    CompetencyDto save(CompetencyRequestDto request);
    Optional<CompetencyDto> update(Long id, CompetencyRequestDto request);
    Optional<CompetencyDto> delete(Long id);
    Optional<CompetencyDto> restore(Long id);
    List<CompetencyDto> findAllDeleted();
}
