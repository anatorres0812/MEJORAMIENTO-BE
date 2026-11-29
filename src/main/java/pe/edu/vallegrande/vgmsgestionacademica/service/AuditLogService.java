package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.dto.auditlog.AuditEntryRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.auditlog.AuditLogDto;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for audit log operations.
 */
public interface AuditLogService {

    /** Return all audit entries ordered by most recent first. */
    List<AuditLogDto> findAll();

    /** Return a single audit entry by ID. */
    Optional<AuditLogDto> findById(Long id);

    /** Return all audit entries for a specific entity type (e.g. "Matricula"). */
    List<AuditLogDto> findByEntity(String entityName);

    /** Return all audit entries for a specific entity record. */
    List<AuditLogDto> findByEntityAndId(String entityName, Long entityId);

    /** Return all audit entries performed by a specific user. */
    List<AuditLogDto> findByUser(String performedBy);

    /** Return all audit entries for a specific action (CREATE | UPDATE | DELETE | RESTORE). */
    List<AuditLogDto> findByAction(String action);

    /**
     * Records a new audit entry from the given request object.
     *
     * @param request all data needed to describe the audit event
     * @return the persisted entry as a DTO
     */
    AuditLogDto record(AuditEntryRequestDto request);
}

