package pe.edu.vallegrande.vgmsgestionacademica.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.vallegrande.vgmsgestionacademica.dto.auditlog.AuditEntryRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.auditlog.AuditLogDto;
import pe.edu.vallegrande.vgmsgestionacademica.model.AuditLog;
import pe.edu.vallegrande.vgmsgestionacademica.repository.AuditLogRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.AuditLogService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository repository;

    @Override
    public List<AuditLogDto> findAll() {
        return repository.findAll().stream()
                .sorted((leftEntry, rightEntry) -> rightEntry.getPerformedAt().compareTo(leftEntry.getPerformedAt()))
                .map(AuditLogDto::from)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<AuditLogDto> findById(Long id) {
        return repository.findById(id).map(AuditLogDto::from);
    }

    @Override
    public List<AuditLogDto> findByEntity(String entityName) {
        return repository.findByEntityNameOrderByPerformedAtDesc(entityName)
                .stream().map(AuditLogDto::from).collect(Collectors.toList());
    }

    @Override
    public List<AuditLogDto> findByEntityAndId(String entityName, Long entityId) {
        return repository.findByEntityNameAndEntityIdOrderByPerformedAtDesc(entityName, entityId)
                .stream().map(AuditLogDto::from).collect(Collectors.toList());
    }

    @Override
    public List<AuditLogDto> findByUser(String performedBy) {
        return repository.findByPerformedByOrderByPerformedAtDesc(performedBy)
                .stream().map(AuditLogDto::from).collect(Collectors.toList());
    }

    @Override
    public List<AuditLogDto> findByAction(String action) {
        return repository.findByActionOrderByPerformedAtDesc(action)
                .stream().map(AuditLogDto::from).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AuditLogDto record(AuditEntryRequestDto request) {
        AuditLog log = AuditLog.builder()
                .entityName(request.entityName())
                .entityId(request.entityId())
                .action(request.action())
                .performedBy(request.performedBy() != null ? request.performedBy() : "system")
                .performedAt(LocalDateTime.now())
                .oldValue(request.oldValue())
                .newValue(request.newValue())
                .ipAddress(request.ipAddress())
                .observations(request.observations())
                .build();
        return AuditLogDto.from(repository.save(log));
    }
}

