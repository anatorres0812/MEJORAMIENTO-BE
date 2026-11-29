
package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.vallegrande.vgmsgestionacademica.model.Enrollment;

import java.util.List;

@Repository
public interface EnrollmentRepository
        extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByStatus(String status);

    List<Enrollment> findByStatusNot(String status);

    List<Enrollment> findByStudent_Id(Long studentId);

    List<Enrollment> findBySection_AcademicPeriod_Id(Long periodId);

    List<Enrollment> findBySection_AcademicPeriod_AcademicYear(
            Integer academicYear
    );

    boolean existsByStudent_IdAndSection_AcademicPeriod_AcademicYearAndStatusNot(
            Long studentId,
            Integer academicYear,
            String status
    );

    long countBySection_Grade_IdAndSection_IdAndSection_AcademicPeriod_AcademicYearAndStatusNot(
            Long gradeId,
            Long sectionId,
            Integer academicYear,
            String status
    );
}
