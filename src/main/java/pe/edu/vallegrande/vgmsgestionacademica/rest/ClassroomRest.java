package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.edu.vallegrande.vgmsgestionacademica.dto.classroom.ClassroomRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.service.ClassroomService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/aulas")
@RequiredArgsConstructor
@Tag(name = "Aulas", description = "Gestión de aulas por nivel, grado y sección")
public class ClassroomRest {

    private final ClassroomService service;

    @GetMapping
    @Operation(summary = "Listar aulas activas")
    public ResponseEntity<List<Map<String, Object>>> findAll(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) Integer year
    ) {
        return ResponseEntity.ok(service.findAll(level, year));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar aula por ID")
    public ResponseEntity<Map<String, Object>> findById(
            @PathVariable Long id
    ) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Aula no encontrada con id: " + id
                        )
                );
    }

    @PostMapping
    @Operation(summary = "Registrar aula")
    public ResponseEntity<Map<String, Object>> create(
            @Valid @RequestBody ClassroomRequestDto dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar aula")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @Valid @RequestBody ClassroomRequestDto dto
    ) {
        return service.update(id, dto)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Aula no encontrada con id: " + id
                        )
                );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar aula")
    public ResponseEntity<Map<String, Object>> delete(
            @PathVariable Long id
    ) {
        return service.delete(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Aula no encontrada con id: " + id
                        )
                );
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Listar aulas eliminadas")
    public ResponseEntity<List<Map<String, Object>>> findDeleted() {
        return ResponseEntity.ok(service.findDeleted());
    }

    @PatchMapping("/{id}/restaurar")
    @Operation(summary = "Restaurar aula")
    public ResponseEntity<Map<String, Object>> restore(
            @PathVariable Long id
    ) {
        return service.restore(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Aula no encontrada con id: " + id
                        )
                );
    }
}