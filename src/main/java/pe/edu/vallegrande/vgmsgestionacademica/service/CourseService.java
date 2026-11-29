package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.dto.course.CourseDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.course.CourseRequestDto;

import java.util.List;
import java.util.Optional;

/**
 * Course lifecycle operations.
 * A course may be assigned to a teacher and to multiple grades; the service
 * resolves those relations before persisting.
 */public interface CourseService {
    List<CourseDto> findAll();
    List<CourseDto> findAllActive();
    List<CourseDto> findByLevel(String level);
    Optional<CourseDto> findById(Long id);
    CourseDto save(CourseRequestDto request);
    Optional<CourseDto> update(Long id, CourseRequestDto request);
    Optional<CourseDto> delete(Long id);
    Optional<CourseDto> restore(Long id);
    List<CourseDto> findAllDeleted();
}



