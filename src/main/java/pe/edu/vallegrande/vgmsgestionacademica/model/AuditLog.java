package pe.edu.vallegrande.vgmsgestionacademica.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Audit log entity — records every CREATE, UPDATE, DELETE and RESTORE
 * operation performed on the main entities of the system.
 */
@Entity
@Table(name = "audit_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Name of the entity affected (e.g. "Matricula", "Nota"). */
    @Column(name = "entity_name", nullable = false, length = 100)
    private String entityName;

    /** Primary key of the affected record. */
    @Column(name = "entity_id")
    private Long entityId;

    /**
     * Action performed: CREATE | UPDATE | DELETE | RESTORE
     */
    @Column(name = "action", nullable = false, length = 20)
    private String action;

    /** Username or identifier of who performed the action. */
    @Column(name = "performed_by", nullable = false, length = 100)
    private String performedBy;

    /** Timestamp when the action was performed. */
    @Column(name = "performed_at", nullable = false)
    private LocalDateTime performedAt;

    /** JSON representation of the record before the change (null for CREATE). */
    @Lob
    @Column(name = "old_value", columnDefinition = "NVARCHAR(MAX)")
    private String oldValue;

    /** JSON representation of the record after the change (null for DELETE). */
    @Lob
    @Column(name = "new_value", columnDefinition = "NVARCHAR(MAX)")
    private String newValue;

    /** IP address of the request origin (optional). */
    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    /** Free-text observations about the action. */
    @Column(name = "observations", length = 500)
    private String observations;
}
