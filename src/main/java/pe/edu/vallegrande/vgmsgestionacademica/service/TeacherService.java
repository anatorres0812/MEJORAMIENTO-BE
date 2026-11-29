package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.model.Teacher;

import java.util.List;
import java.util.Optional;

/**
 * Teacher lifecycle operations.
 * When a teacher is saved or updated the service keeps the corresponding
 * User account in sync via {@link UserTeacherSyncService}.
 */public interface TeacherService {
    List<Teacher> findAll();
    List<Teacher> findAllActive();
    List<Teacher> findAllInactive();
    Optional<Teacher> findById(Long id);
    Teacher save(Teacher teacher);
    Optional<Teacher> update(Long id, Teacher teacher);
    Optional<Teacher> delete(Long id);
    Optional<Teacher> restore(Long id);
    List<Teacher> findAllDeleted();
}



