package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import pe.edu.vallegrande.vgmsgestionacademica.dto.score.ScoreDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.score.ScoreRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.service.ScoreService;

import java.util.List;

@RestController
@RequestMapping("/api/notas")
@RequiredArgsConstructor
@Tag(name = "Notas", description = "GestiÃ³n de notas/calificaciones")
public class ScoreRest {

    private final ScoreService service;

    @GetMapping
    @Operation(summary = "List notes (optional filter by enrollmentId, courseId+periodId, studentId)")
    public ResponseEntity<List<ScoreDto>> list(
            @RequestParam(required = false) Long enrollmentId,
            @RequestParam(name = "cursoId", required = false) Long courseId,
            @RequestParam(name = "periodoId", required = false) Long periodId,
            @RequestParam(required = false) Long studentId) {
        if (enrollmentId != null)
            return ResponseEntity.ok(service.findByEnrollment(enrollmentId));
        if (studentId != null)
            return ResponseEntity.ok(service.findByStudent(studentId));
        if (courseId != null && periodId != null)
            return ResponseEntity.ok(service.findByCourseAndPeriod(courseId, periodId));
        return ResponseEntity.ok(service.findAllActive());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID")
    public ResponseEntity<ScoreDto> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Nota no encontrada con id: " + id));
    }

    @PostMapping
    @Operation(summary = "Registrar una nota")
    public ResponseEntity<ScoreDto> create(@Valid @RequestBody ScoreRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(request));
    }

    @PostMapping("/lote")
    @Operation(summary = "Registrar notas en lote (masivo)")
    public ResponseEntity<List<ScoreDto>> createBatch(@Valid @RequestBody List<ScoreRequestDto> requests) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveAll(requests));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar nota")
    public ResponseEntity<ScoreDto> update(@PathVariable Long id, @Valid @RequestBody ScoreRequestDto request) {
        return service.update(id, request)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Nota no encontrada con id: " + id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "EliminaciÃ³n lÃ³gica")
    public ResponseEntity<ScoreDto> delete(@PathVariable Long id) {
        return service.delete(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Nota no encontrada con id: " + id));
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restaurar nota")
    public ResponseEntity<ScoreDto> restore(@PathVariable Long id) {
        return service.restore(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Nota no encontrada con id: " + id));
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Listar eliminados (soft delete)")
    public ResponseEntity<List<ScoreDto>> findAllDeleted() {
        return ResponseEntity.ok(service.findAllDeleted());
    }
}



