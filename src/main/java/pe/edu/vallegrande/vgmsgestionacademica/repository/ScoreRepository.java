package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vgmsgestionacademica.model.Score;

import java.util.List;

@Repository
/**
 * Persistence for {@link Score} records.
 * All relation-based queries use the {@code _} separator because the fields
 * are {@code @ManyToOne} associations, not direct columns.
 */public interface ScoreRepository extends JpaRepository<Score, Long> {
    List<Score> findByStatus(String status);
    // Todos usan _ porque son campos @ManyToOne
    List<Score> findByEnrollment_Id(Long enrollmentId);
    List<Score> findByCourse_Id(Long courseId);
    List<Score> findByPeriod_Id(Long periodId);
    List<Score> findByCompetency_Id(Long competencyId);
    List<Score> findByEnrollment_IdAndCourse_Id(Long enrollmentId, Long courseId);
    List<Score> findByPeriod_IdAndCourse_Id(Long periodId, Long courseId);
}
