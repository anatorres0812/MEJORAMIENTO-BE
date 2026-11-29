package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vgmsgestionacademica.model.Contact;

import java.util.List;

@Repository
/**
 * Persistence for {@link Contact} messages.
 */public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByStatusOrderBySentAtDesc(String status);
    List<Contact> findAllByOrderBySentAtDesc();
}
