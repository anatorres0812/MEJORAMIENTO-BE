package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vgmsgestionacademica.model.User;

import java.util.Optional;

@Repository
/**
 * Persistence for {@link User} accounts.
 */public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
}
