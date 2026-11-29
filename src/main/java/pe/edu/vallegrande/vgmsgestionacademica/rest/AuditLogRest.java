package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.vallegrande.vgmsgestionacademica.dto.auditlog.AuditLogDto;
import pe.edu.vallegrande.vgmsgestionacademica.service.AuditLogService;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;

import java.util.List;

/**
 * REST controller — exposes the audit log for administrators.
 * All endpoints are read-only; entries are created automatically
 * by the services when performing CREATE, UPDATE, DELETE and RESTORE.
 */
@RestController
@RequestMapping("/api/audit-log")
@RequiredArgsConstructor
@Tag(name = "Audit Log", description = "Read-only access to the system audit trail")
public class AuditLogRest {

    private final AuditLogService service;

    @GetMapping
    @Operation(summary = "List all audit entries (most recent first). "
            + "Optional filters: entity, entityId, user, action")
    public ResponseEntity<List<AuditLogDto>> list(
            @RequestParam(required = false) String entity,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) String user,
            @RequestParam(required = false) String action) {

        if (entity != null && entityId != null)
            return ResponseEntity.ok(service.findByEntityAndId(entity, entityId));
        if (entity != null)
            return ResponseEntity.ok(service.findByEntity(entity));
        if (user != null)
            return ResponseEntity.ok(service.findByUser(user));
        if (action != null)
            return ResponseEntity.ok(service.findByAction(action));

        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single audit entry by ID")
    public ResponseEntity<AuditLogDto> getById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de auditoría no encontrado con id: " + id));
    }
}

