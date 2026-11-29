
package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vgmsgestionacademica.model.Section;

import java.util.List;
import java.util.Optional;

@Repository
public interface SectionRepository extends JpaRepository<Section, Long> {

    List<Section> findByStatus(String status);

    List<Section> findByGrade_Id(Long gradeId);

    List<Section> findByGrade_IdAndStatus(Long gradeId, String status);

    Optional<Section> findByGrade_IdAndNameAndStatus(
            Long gradeId,
            String name,
            String status
    );

    boolean existsByGrade_IdAndNameAndStatus(
            Long gradeId,
            String name,
            String status
    );
}
