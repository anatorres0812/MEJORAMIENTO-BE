package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.dto.score.ScoreDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.score.ScoreRequestDto;

import java.util.List;
import java.util.Optional;

/**
 * Score (grade) lifecycle operations.
 * Enforces that at most one score exists per enrollment+competency+period
 * combination. Supports single-row and batch save.
 */public interface ScoreService {
    List<ScoreDto> findAllActive();
    List<ScoreDto> findByEnrollment(Long enrollmentId);
    List<ScoreDto> findByCourseAndPeriod(Long courseId, Long periodId);
    List<ScoreDto> findByStudent(Long studentId);
    Optional<ScoreDto> findById(Long id);
    ScoreDto save(ScoreRequestDto request);
    List<ScoreDto> saveAll(List<ScoreRequestDto> requests);
    Optional<ScoreDto> update(Long id, ScoreRequestDto request);
    Optional<ScoreDto> delete(Long id);
    Optional<ScoreDto> restore(Long id);
    List<ScoreDto> findAllDeleted();
}



