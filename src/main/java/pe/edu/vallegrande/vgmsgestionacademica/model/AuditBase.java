package pe.edu.vallegrande.vgmsgestionacademica.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Abstract base class with four audit timestamp columns.
 * Automatically managed by Spring Data JPA Auditing.
 *
 * - created_at  : set once on INSERT, never updated
 * - updated_at  : set on every save (INSERT + UPDATE)
 * - deleted_at  : set manually by the service when performing a soft-delete
 * - restored_at : set manually by the service when restoring a soft-deleted record
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditBase {

    /** Timestamp when the record was created. Set once, never updated. */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Timestamp of the last update. Refreshed on every save. */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Timestamp when the record was soft-deleted. Null while active. */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /** Timestamp when the record was restored after a soft-delete. Null if never restored. */
    @Column(name = "restored_at")
    private LocalDateTime restoredAt;
}
