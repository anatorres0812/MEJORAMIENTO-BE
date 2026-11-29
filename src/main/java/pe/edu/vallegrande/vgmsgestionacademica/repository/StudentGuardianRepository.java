
package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vgmsgestionacademica.model.StudentGuardian;
import pe.edu.vallegrande.vgmsgestionacademica.model.StudentGuardianId;

import java.util.List;

@Repository
public interface StudentGuardianRepository
        extends JpaRepository<StudentGuardian, StudentGuardianId> {

    List<StudentGuardian> findByStudent_Id(Long studentId);

    List<StudentGuardian> findByGuardian_Id(Long guardianId);

    boolean existsByStudent_IdAndGuardian_Id(Long studentId, Long guardianId);
}
