package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vgmsgestionacademica.model.Teacher;

import java.util.List;
import java.util.Optional;

@Repository
/**
 * Persistence for {@link Teacher} records.
 * Provides lookup by email, used by the login flow and by the user-sync service.
 */public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    Optional<Teacher> findByEmail(String email);

    Optional<Teacher> findByDocumentNumber(String documentNumber);

    List<Teacher> findByStatusNot(String status);

    List<Teacher> findByStatus(String status);
}
