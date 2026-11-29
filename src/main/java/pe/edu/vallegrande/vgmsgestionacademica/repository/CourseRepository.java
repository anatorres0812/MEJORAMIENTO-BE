package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vgmsgestionacademica.model.Course;

import java.util.List;

@Repository
/**
 * Persistence for {@link Course} records.
 */public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByStatus(String status);
    List<Course> findByLevel(String level);
    List<Course> findByLevelAndStatus(String level, String status);
}
