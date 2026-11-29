package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.model.Teacher;
import pe.edu.vallegrande.vgmsgestionacademica.service.TeacherService;

import java.util.List;

@RestController
@RequestMapping("/api/profesores")
@RequiredArgsConstructor
@Tag(name = "Profesores", description = "GestiÃ³n de profesores")
public class TeacherRest {

    private final TeacherService service;

    @GetMapping
    @Operation(summary = "Listar todos")
    public ResponseEntity<List<Teacher>> findAll() { return ResponseEntity.ok(service.findAll()); }

    @GetMapping("/activos")
    @Operation(summary = "Listar activos")
    public ResponseEntity<List<Teacher>> findAllActive() { return ResponseEntity.ok(service.findAllActive()); }

    @GetMapping("/inactivos")
    @Operation(summary = "Listar inactivos")
    public ResponseEntity<List<Teacher>> findAllInactive() { return ResponseEntity.ok(service.findAllInactive()); }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID")
    public ResponseEntity<Teacher> findById(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElseThrow(() -> new ResourceNotFoundException("Profesor no encontrado con id: " + id));
    }

    @PostMapping
    @Operation(summary = "Crear profesor")
    public ResponseEntity<Teacher> create(@Valid @RequestBody Teacher teacher) {
        teacher.setId(null); // prevents the client from forcing a specific id on a new record
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(teacher));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar profesor")
    public ResponseEntity<Teacher> update(@PathVariable Long id, @Valid @RequestBody Teacher teacher) {
        return service.update(id, teacher).map(ResponseEntity::ok).orElseThrow(() -> new ResourceNotFoundException("Profesor no encontrado con id: " + id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "EliminaciÃ³n lÃ³gica")
    public ResponseEntity<Teacher> delete(@PathVariable Long id) {
        return service.delete(id).map(ResponseEntity::ok).orElseThrow(() -> new ResourceNotFoundException("Profesor no encontrado con id: " + id));
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restaurar profesor")
    public ResponseEntity<Teacher> restore(@PathVariable Long id) {
        return service.restore(id).map(ResponseEntity::ok).orElseThrow(() -> new ResourceNotFoundException("Profesor no encontrado con id: " + id));
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Listar eliminados (soft delete)")
    public ResponseEntity<List<Teacher>> findAllDeleted() {
        return ResponseEntity.ok(service.findAllDeleted());
    }
}



