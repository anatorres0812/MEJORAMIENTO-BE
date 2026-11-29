
package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.vallegrande.vgmsgestionacademica.model.Competency;

import java.util.List;

@Repository
public interface CompetencyRepository
        extends JpaRepository<Competency, Long> {

    List<Competency> findByStatus(String status);

    List<Competency> findByCourse_Id(Long courseId);

    List<Competency> findByLevel(String level);

    List<Competency> findByCourse_IdAndLevel(
            Long courseId,
            String level
    );
}
