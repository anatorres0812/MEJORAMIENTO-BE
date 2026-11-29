
package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vgmsgestionacademica.model.Guardian;

import java.util.Optional;

@Repository
public interface GuardianRepository extends JpaRepository<Guardian, Long> {

    Optional<Guardian> findByDocumentNumber(String documentNumber);
}
