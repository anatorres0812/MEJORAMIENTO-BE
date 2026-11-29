package pe.edu.vallegrande.vgmsgestionacademica.dto.auditlog;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.vallegrande.vgmsgestionacademica.model.AuditLog;

import java.time.LocalDateTime;

/**
 * Response DTO for AuditLog — flattens the entity for the frontend.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogDto {

    private Long id;
    private String entityName;
    private Long entityId;
    private String action;        // CREATE | UPDATE | DELETE | RESTORE
    private String performedBy;
    private LocalDateTime performedAt;
    private String oldValue;
    private String newValue;
    private String ipAddress;
    private String observations;

    public static AuditLogDto from(AuditLog log) {
        if (log == null) return null;
        return AuditLogDto.builder()
                .id(log.getId())
                .entityName(log.getEntityName())
                .entityId(log.getEntityId())
                .action(log.getAction())
                .performedBy(log.getPerformedBy())
                .performedAt(log.getPerformedAt())
                .oldValue(log.getOldValue())
                .newValue(log.getNewValue())
                .ipAddress(log.getIpAddress())
                .observations(log.getObservations())
                .build();
    }
}
