
package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.model.Grade;

import java.util.List;
import java.util.Optional;

/**
 * Grade lifecycle operations.
 *
 * Grades represent school years (e.g. 1st grade, 2nd grade)
 * within an education level (INICIAL / PRIMARIA / SECUNDARIA).
 */
public interface GradeService {

    List<Grade> findAll();

    List<Grade> findAllActive();

    List<Grade> findByLevel(String level);

    Optional<Grade> findById(Long id);

    Grade save(Grade grade);

    Optional<Grade> update(Long id, Grade grade);

    Optional<Grade> delete(Long id);

    Optional<Grade> restore(Long id);

    List<Grade> findAllDeleted();
}
