
package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.vallegrande.vgmsgestionacademica.model.Classroom;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassroomRepository extends JpaRepository<Classroom, Long> {

    List<Classroom> findByEducationLevel(String educationLevel);

    List<Classroom> findByAcademicYear(Integer academicYear);

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);

    boolean existsByGrade_IdAndSection_IdAndAcademicYear(
            Long gradeId,
            Long sectionId,
            Integer academicYear
    );

    boolean existsByGrade_IdAndSection_IdAndAcademicYearAndIdNot(
            Long gradeId,
            Long sectionId,
            Integer academicYear,
            Long id
    );

    Optional<Classroom> findFirstByGrade_IdAndSection_IdAndAcademicYear(
            Long gradeId,
            Long sectionId,
            Integer academicYear
    );
}
