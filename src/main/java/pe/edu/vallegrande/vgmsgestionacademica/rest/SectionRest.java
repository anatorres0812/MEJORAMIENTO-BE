package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.vallegrande.vgmsgestionacademica.dto.classroom.SectionRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.model.Section;
import pe.edu.vallegrande.vgmsgestionacademica.service.SectionService;

import java.util.List;

@RestController
@RequestMapping("/api/secciones")
@RequiredArgsConstructor
@Tag(name = "Secciones", description = "Gestion de secciones")
public class SectionRest {

    private final SectionService sectionService;

    @GetMapping
    @Operation(summary = "Listar todas")
    public ResponseEntity<List<Section>> findAll() {
        return ResponseEntity.ok(sectionService.findAll());
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar activas")
    public ResponseEntity<List<Section>> findAllActive() {
        return ResponseEntity.ok(sectionService.findAllActive());
    }

    @GetMapping("/grado/{gradoId}")
    @Operation(summary = "Listar por grado")
    public ResponseEntity<List<Section>> findByGrade(@PathVariable("gradoId") Long gradeId) {
        return ResponseEntity.ok(sectionService.findByGrade(gradeId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID")
    public ResponseEntity<Section> findById(@PathVariable Long id) {
        return sectionService.findById(id).map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sección no encontrada con id: " + id));
    }

    @PostMapping
    @Operation(summary = "Crear seccion")
    public ResponseEntity<Section> create(@Valid @RequestBody SectionRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sectionService.save(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar seccion")
    public ResponseEntity<Section> update(
            @PathVariable Long id,
            @Valid @RequestBody SectionRequestDto request) {
        return sectionService.update(id, request)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sección no encontrada con id: " + id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminacion logica")
    public ResponseEntity<Section> delete(@PathVariable Long id) {
        return sectionService.delete(id).map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sección no encontrada con id: " + id));
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restaurar seccion")
    public ResponseEntity<Section> restore(@PathVariable Long id) {
        return sectionService.restore(id).map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sección no encontrada con id: " + id));
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Listar eliminados")
    public ResponseEntity<List<Section>> findAllDeleted() {
        return ResponseEntity.ok(sectionService.findAllDeleted());
    }
}
