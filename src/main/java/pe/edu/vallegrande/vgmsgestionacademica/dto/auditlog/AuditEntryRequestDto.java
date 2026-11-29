package pe.edu.vallegrande.vgmsgestionacademica.dto.auditlog;

/**
 * Groups the data needed to record one audit entry.
 *
 * <p>Replaces the eight-parameter signature of
 * {@link pe.edu.vallegrande.vgmsgestionacademica.service.AuditLogService#record}
 * so that callers pass a single object and the method stays within the
 * five-parameter limit. Use the builder to construct instances.</p>
 */
public record AuditEntryRequestDto(
        String entityName,
        Long   entityId,
        String action,
        String performedBy,
        String oldValue,
        String newValue,
        String ipAddress,
        String observations
) {
    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private String entityName;
        private Long   entityId;
        private String action;
        private String performedBy;
        private String oldValue;
        private String newValue;
        private String ipAddress;
        private String observations;

        public Builder entityName(String v)    { this.entityName    = v; return this; }
        public Builder entityId(Long v)        { this.entityId      = v; return this; }
        public Builder action(String v)        { this.action        = v; return this; }
        public Builder performedBy(String v)   { this.performedBy   = v; return this; }
        public Builder oldValue(String v)      { this.oldValue      = v; return this; }
        public Builder newValue(String v)      { this.newValue      = v; return this; }
        public Builder ipAddress(String v)     { this.ipAddress     = v; return this; }
        public Builder observations(String v)  { this.observations  = v; return this; }

        public AuditEntryRequestDto build() {
            return new AuditEntryRequestDto(
                    entityName, entityId, action, performedBy,
                    oldValue, newValue, ipAddress, observations);
        }
    }
}
