package pe.edu.vallegrande.vgmsgestionacademica.service.impl;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.vallegrande.vgmsgestionacademica.util.AuditHelper;
import pe.edu.vallegrande.vgmsgestionacademica.dto.score.ScoreDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.score.ScoreRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.model.*;
import pe.edu.vallegrande.vgmsgestionacademica.repository.*;
import pe.edu.vallegrande.vgmsgestionacademica.dto.auditlog.AuditEntryRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.service.AuditLogService;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.service.ScoreService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class ScoreServiceImpl implements ScoreService {

    private static final String SCORE_AD = "AD";
    private static final String SCORE_A  = "A";
    private static final String SCORE_B  = "B";
    private static final String SCORE_C  = "C";
    private static final String BATCH_INSERT_OBSERVATION = "Batch insert of %d grades";

    private final ScoreRepository        repository;
    private final EnrollmentRepository   enrollmentRepo;
    private final CompetencyRepository competencyRepo;
    private final CourseRepository       courseRepo;
    private final PeriodRepository     periodRepo;
    private final TeacherRepository    teacherRepo;
    private final AuditLogService       auditLogService;

    // ── Queries ──────────────────────────────────────────────────────────────

    @Override
    public List<ScoreDto> findAllActive() {
        return repository.findByStatus(EntityStatus.ACTIVE).stream()
                .map(ScoreDto::from).collect(Collectors.toList());
    }

    @Override
    public List<ScoreDto> findByEnrollment(Long enrollmentId) {
        return repository.findByEnrollment_Id(enrollmentId).stream()
                .map(ScoreDto::from).collect(Collectors.toList());
    }

    @Override
    public List<ScoreDto> findByCourseAndPeriod(Long courseId, Long periodId) {
        return repository.findByPeriod_IdAndCourse_Id(periodId, courseId).stream()
                .map(ScoreDto::from).collect(Collectors.toList());
    }

    @Override
    public List<ScoreDto> findByStudent(Long studentId) {
        return enrollmentRepo.findByStudent_Id(studentId).stream()
                .flatMap(m -> repository.findByEnrollment_Id(m.getId()).stream())
                .map(ScoreDto::from)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ScoreDto> findById(Long id) {
        return repository.findById(id).map(ScoreDto::from);
    }

    @Override
    public List<ScoreDto> findAllDeleted() {
        return repository.findByStatus(EntityStatus.DELETED).stream()
                .map(ScoreDto::from).collect(Collectors.toList());
    }

    // ── Mutations ────────────────────────────────────────────────────────────

    @Override
    public ScoreDto save(ScoreRequestDto req) {
        validateGrade(req);
        checkDuplicate(req, null);
        Score score = toEntity(req);
        score.setStatus(EntityStatus.ACTIVE);
        if (score.getRegistrationDate() == null) score.setRegistrationDate(LocalDate.now().toString());

        ScoreDto saved = ScoreDto.from(repository.save(score));

        auditLogService.record(AuditEntryRequestDto.builder()
                .entityName("Nota").entityId(saved.getId()).action("CREATE")
                .performedBy(AuditHelper.currentUser()).newValue(AuditHelper.toJson(saved))
                .ipAddress(AuditHelper.currentIp()).build());

        return saved;
    }

    @Override
    public List<ScoreDto> saveAll(List<ScoreRequestDto> requests) {
        requests.forEach(req -> {
            validateGrade(req);
            checkDuplicate(req, null);
        });
        List<Score> scores = requests.stream().map(req -> {
            Score n = toEntity(req);
            n.setStatus(EntityStatus.ACTIVE);
            if (n.getRegistrationDate() == null) n.setRegistrationDate(LocalDate.now().toString());
            return n;
        }).collect(Collectors.toList());

        List<ScoreDto> saved = repository.saveAll(scores).stream()
                .map(ScoreDto::from).collect(Collectors.toList());

        // Single audit entry that records the batch; individual row ids are not stored
        // because the batch may contain hundreds of rows and id-level granularity is not required.
        auditLogService.record(AuditEntryRequestDto.builder()
                .entityName("Nota").entityId(null).action("CREATE")
                .performedBy(AuditHelper.currentUser()).newValue(AuditHelper.toJson(saved))
                .ipAddress(AuditHelper.currentIp())
                .observations(String.format(BATCH_INSERT_OBSERVATION, saved.size())).build());

        return saved;
    }

    @Override
    public Optional<ScoreDto> update(Long id, ScoreRequestDto req) {
        return repository.findById(id).map(n -> {
            ScoreDto before = ScoreDto.from(n);

            n.setScore(req.getScore());
            if (req.getNotes() != null) n.setNotes(req.getNotes());

            ScoreDto updated = ScoreDto.from(repository.save(n));

            auditLogService.record(AuditEntryRequestDto.builder()
                    .entityName("Nota").entityId(id).action("UPDATE")
                    .performedBy(AuditHelper.currentUser())
                    .oldValue(AuditHelper.toJson(before)).newValue(AuditHelper.toJson(updated))
                    .ipAddress(AuditHelper.currentIp()).build());

            return updated;
        });
    }

    @Override
    public Optional<ScoreDto> delete(Long id) {
        return repository.findById(id).map(n -> softDelete(id, n));
    }

    @Override
    public Optional<ScoreDto> restore(Long id) {
        return repository.findById(id).map(n -> softRestore(id, n));
    }

    private ScoreDto softDelete(Long id, Score n) {
        ScoreDto before = ScoreDto.from(n);
        n.setStatus(EntityStatus.DELETED);
        n.setDeletedAt(java.time.LocalDateTime.now());
        ScoreDto deleted = ScoreDto.from(repository.save(n));
        auditLogService.record(AuditEntryRequestDto.builder()
                .entityName("Nota").entityId(id).action("DELETE")
                .performedBy(AuditHelper.currentUser()).oldValue(AuditHelper.toJson(before))
                .ipAddress(AuditHelper.currentIp()).build());
        return deleted;
    }

    private ScoreDto softRestore(Long id, Score n) {
        ScoreDto before = ScoreDto.from(n);
        n.setStatus(EntityStatus.ACTIVE);
        n.setDeletedAt(null);
        n.setRestoredAt(java.time.LocalDateTime.now());
        ScoreDto restored = ScoreDto.from(repository.save(n));
        auditLogService.record(AuditEntryRequestDto.builder()
                .entityName("Nota").entityId(id).action("RESTORE")
                .performedBy(AuditHelper.currentUser())
                .oldValue(AuditHelper.toJson(before)).newValue(AuditHelper.toJson(restored))
                .ipAddress(AuditHelper.currentIp()).build());
        return restored;
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    // Only AD, A, B, C are valid; any other value is rejected before persisting to avoid corrupt data.
    private void validateGrade(ScoreRequestDto req) {
        if (req.getScore() == null || req.getScore().isBlank())
            throw new IllegalArgumentException("La calificacion es obligatoria.");
        String scoreValue = req.getScore().trim().toUpperCase();
        if (!scoreValue.equals(SCORE_AD) && !scoreValue.equals(SCORE_A)
                && !scoreValue.equals(SCORE_B) && !scoreValue.equals(SCORE_C))
            throw new IllegalArgumentException(
                    "La calificacion debe ser AD, A, B o C. Valor recibido: " + req.getScore());
        req.setScore(scoreValue);
    }

    // A second score for the same enrollment+competency+period triple would make it impossible
    // to determine which is authoritative; reject it here before it reaches the database.
    private void checkDuplicate(ScoreRequestDto req, Long excludeId) {
        if (req.getEnrollmentId() == null || req.getCompetencyId() == null || req.getPeriodId() == null)
            return;
        List<Score> existing = repository.findByEnrollment_Id(req.getEnrollmentId())
                .stream()
                .filter(n -> !EntityStatus.DELETED.equals(n.getStatus()))
                .filter(n -> n.getCompetency() != null
                        && n.getCompetency().getId().equals(req.getCompetencyId()))
                .filter(n -> n.getPeriod() != null
                        && n.getPeriod().getId().equals(req.getPeriodId()))
                .filter(n -> excludeId == null || !n.getId().equals(excludeId))
                .toList();
        if (!existing.isEmpty())
            throw new IllegalStateException(
                    "A score for enrollmentId=" + req.getEnrollmentId()
                    + ", competencyId=" + req.getCompetencyId()
                    + ", periodId=" + req.getPeriodId()
                    + " already exists (scoreId=" + existing.get(0).getId() + ").");
    }

    private Score toEntity(ScoreRequestDto req) {
        Score score = new Score();
        if (req.getEnrollmentId() != null)
            score.setEnrollment(enrollmentRepo.findById(req.getEnrollmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Matricula no encontrada: " + req.getEnrollmentId())));
        if (req.getCompetencyId() != null)
            score.setCompetency(competencyRepo.findById(req.getCompetencyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Competencia no encontrada: " + req.getCompetencyId())));
        if (req.getCourseId() != null)
            score.setCourse(courseRepo.findById(req.getCourseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado: " + req.getCourseId())));
        if (req.getPeriodId() != null)
            score.setPeriod(periodRepo.findById(req.getPeriodId())
                    .orElseThrow(() -> new ResourceNotFoundException("Periodo no encontrado: " + req.getPeriodId())));
        if (req.getTeacherId() != null)
            score.setTeacher(teacherRepo.findById(req.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Profesor no encontrado: " + req.getTeacherId())));
        score.setScore(req.getScore());
        score.setNotes(req.getNotes());
        score.setRegistrationDate(req.getRegistrationDate());
        return score;
    }
}
