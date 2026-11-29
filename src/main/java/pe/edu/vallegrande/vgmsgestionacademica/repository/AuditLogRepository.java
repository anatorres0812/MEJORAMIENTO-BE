package pe.edu.vallegrande.vgmsgestionacademica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.vgmsgestionacademica.model.AuditLog;

import java.util.List;

/**
 * Repository for the audit_log table.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    /** Find all audit entries for a specific entity type. */
    List<AuditLog> findByEntityNameOrderByPerformedAtDesc(String entityName);

    /** Find all audit entries for a specific entity record. */
    List<AuditLog> findByEntityNameAndEntityIdOrderByPerformedAtDesc(
            String entityName, Long entityId);

    /** Find all audit entries by a specific user. */
    List<AuditLog> findByPerformedByOrderByPerformedAtDesc(String performedBy);

    /** Find all audit entries for a specific action type. */
    List<AuditLog> findByActionOrderByPerformedAtDesc(String action);
}
