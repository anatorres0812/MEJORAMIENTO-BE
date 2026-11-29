package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.dto.classroom.SectionRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.model.Section;

import java.util.List;
import java.util.Optional;

/**
 * Section lifecycle operations.
 * Sections (e.g. A, B, C) are associated with a grade and define the
 * classroom groups within a school year.
 */
public interface SectionService {
    List<Section> findAll();
    List<Section> findAllActive();
    List<Section> findByGrade(Long gradeId);
    Optional<Section> findById(Long id);
    Section save(SectionRequestDto request);
    Optional<Section> update(Long id, SectionRequestDto request);
    Optional<Section> delete(Long id);
    Optional<Section> restore(Long id);
    List<Section> findAllDeleted();
}
