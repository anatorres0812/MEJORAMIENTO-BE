package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vgmsgestionacademica.model.Administrator;

import java.util.Optional;

@Repository
/**
 * Persistence for {@link Administrator} accounts.
 */public interface AdministratorRepository
        extends JpaRepository<Administrator, Long> {

    Optional<Administrator> findByEmail(String email);
}
