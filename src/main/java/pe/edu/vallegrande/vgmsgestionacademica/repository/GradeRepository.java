package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vgmsgestionacademica.model.Grade;

import java.util.List;

@Repository
/**
 * Persistence for {@link Grade} records.
 */public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByStatus(String status);
    List<Grade> findByLevel(String level);
    List<Grade> findByLevelAndStatus(String level, String status);
}
