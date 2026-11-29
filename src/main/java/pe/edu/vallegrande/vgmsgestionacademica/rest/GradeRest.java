package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import pe.edu.vallegrande.vgmsgestionacademica.model.Grade;
import pe.edu.vallegrande.vgmsgestionacademica.service.GradeService;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;

import java.util.List;

@RestController
@RequestMapping("/api/grados")
@RequiredArgsConstructor
@Tag(name = "Grados", description = "GestiÃ³n de grados")
public class GradeRest {

    private final GradeService service;

    @GetMapping
    @Operation(summary = "Listar todos")
    public ResponseEntity<List<Grade>> findAll() { return ResponseEntity.ok(service.findAll()); }

    @GetMapping("/activos")
    @Operation(summary = "Listar activos")
    public ResponseEntity<List<Grade>> findAllActive() { return ResponseEntity.ok(service.findAllActive()); }

    @GetMapping("/nivel/{nivel}")
    @Operation(summary = "Listar por nivel (INICIAL|PRIMARIA|SECUNDARIA)")
    public ResponseEntity<List<Grade>> findByLevel(@PathVariable("nivel") String level) {
        return ResponseEntity.ok(service.findByLevel(level));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID")
    public ResponseEntity<Grade> findById(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElseThrow(() -> new ResourceNotFoundException("Grado no encontrado con id: " + id));
    }

    @PostMapping
    @Operation(summary = "Crear grado")
    public ResponseEntity<Grade> create(@Valid @RequestBody Grade grade) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(grade));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar grado")
    public ResponseEntity<Grade> update(@PathVariable Long id, @Valid @RequestBody Grade grade) {
        return service.update(id, grade).map(ResponseEntity::ok).orElseThrow(() -> new ResourceNotFoundException("Grado no encontrado con id: " + id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "EliminaciÃ³n lÃ³gica")
    public ResponseEntity<Grade> delete(@PathVariable Long id) {
        return service.delete(id).map(ResponseEntity::ok).orElseThrow(() -> new ResourceNotFoundException("Grado no encontrado con id: " + id));
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restaurar grado")
    public ResponseEntity<Grade> restore(@PathVariable Long id) {
        return service.restore(id).map(ResponseEntity::ok).orElseThrow(() -> new ResourceNotFoundException("Grado no encontrado con id: " + id));
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Listar eliminados (soft delete)")
    public ResponseEntity<List<Grade>> findAllDeleted() {
        return ResponseEntity.ok(service.findAllDeleted());
    }
}



