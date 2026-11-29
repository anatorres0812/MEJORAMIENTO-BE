
package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.edu.vallegrande.vgmsgestionacademica.dto.competency.CompetencyDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.competency.CompetencyRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.service.CompetencyService;

import java.util.List;

@RestController
@RequestMapping("/api/competencias")
@RequiredArgsConstructor
@Tag(
    name = "Competencias",
    description = "Gestión de competencias académicas"
)
public class CompetencyRest {

    private final CompetencyService service;

    @GetMapping
    @Operation(summary = "Listar competencias con filtros")
    public ResponseEntity<List<CompetencyDto>> list(
            @RequestParam(name = "cursoId", required = false)
            Long courseId,

            @RequestParam(name = "nivel", required = false)
            String level) {

        if (courseId != null && level != null) {
            return ResponseEntity.ok(
                    service.findByCourseAndLevel(courseId, level)
            );
        }

        if (courseId != null) {
            return ResponseEntity.ok(
                    service.findByCourse(courseId)
            );
        }

        if (level != null) {
            return ResponseEntity.ok(
                    service.findByLevel(level)
            );
        }

        return ResponseEntity.ok(service.findAllActive());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar competencia por ID")
    public ResponseEntity<CompetencyDto> findById(
            @PathVariable Long id) {

        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Competencia no encontrada con id: " + id
                        )
                );
    }

    @PostMapping
    @Operation(summary = "Registrar competencia")
    public ResponseEntity<CompetencyDto> create(
            @Valid @RequestBody CompetencyRequestDto request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.save(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar competencia")
    public ResponseEntity<CompetencyDto> update(
            @PathVariable Long id,
            @Valid @RequestBody CompetencyRequestDto request) {

        return service.update(id, request)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Competencia no encontrada con id: " + id
                        )
                );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar competencia")
    public ResponseEntity<CompetencyDto> delete(
            @PathVariable Long id) {

        return service.delete(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Competencia no encontrada con id: " + id
                        )
                );
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restaurar competencia")
    public ResponseEntity<CompetencyDto> restore(
            @PathVariable Long id) {

        return service.restore(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Competencia no encontrada con id: " + id
                        )
                );
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Listar competencias eliminadas")
    public ResponseEntity<List<CompetencyDto>> findAllDeleted() {

        return ResponseEntity.ok(service.findAllDeleted());
    }
}
