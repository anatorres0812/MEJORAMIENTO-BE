package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vgmsgestionacademica.model.Student;

import java.util.List;
import java.util.Optional;

@Repository
/**
 * Persistence for {@link Student} records.
 * Provides lookup by document number (DNI) and uniqueness checks for student codes.
 */public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByDocumentNumber(String documentNumber);

    boolean existsByStudentCode(String studentCode);

    boolean existsByStudentCodeAndIdNot(String studentCode, Long id);

    List<Student> findByStatus(String status);
}
