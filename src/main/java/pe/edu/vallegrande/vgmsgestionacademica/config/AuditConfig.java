package pe.edu.vallegrande.vgmsgestionacademica.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

/**
 * Enables Spring Data JPA Auditing so that @CreatedDate and @LastModifiedDate
 * in AuditBase are populated automatically on every save.
 *
 * AuditorAware is kept as a no-op bean (returns "system") because the new
 * audit design uses timestamp columns only (created_at, updated_at,
 * deleted_at, restored_at) and does not store the acting user in the base
 * class. User tracking is handled exclusively by the audit_log table.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class AuditConfig {

    // The JPA auditor identifier used when no acting user is available.
    // User-level tracking is handled by the audit_log table instead.
    private static final String SYSTEM_AUDITOR = "system";

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> Optional.of(SYSTEM_AUDITOR);
    }
}
