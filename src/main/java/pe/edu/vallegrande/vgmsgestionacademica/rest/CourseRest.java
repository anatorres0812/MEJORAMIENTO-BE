
package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.edu.vallegrande.vgmsgestionacademica.dto.course.CourseDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.course.CourseRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.service.CourseService;

import java.util.List;

@RestController
@RequestMapping("/api/cursos")
@RequiredArgsConstructor
@Tag(
    name = "Cursos",
    description = "Gestión de cursos con profesor encargado y grados"
)
public class CourseRest {

    private final CourseService service;

    @GetMapping
    @Operation(summary = "Listar cursos")
    public ResponseEntity<List<CourseDto>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar cursos activos")
    public ResponseEntity<List<CourseDto>> findAllActive() {
        return ResponseEntity.ok(service.findAllActive());
    }

    @GetMapping("/nivel/{nivel}")
    @Operation(summary = "Listar cursos por nivel educativo")
    public ResponseEntity<List<CourseDto>> findByLevel(
            @PathVariable("nivel") String level) {
        return ResponseEntity.ok(service.findByLevel(level));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar curso por ID")
    public ResponseEntity<CourseDto> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Curso no encontrado con id: " + id
                    )
                );
    }

    @PostMapping
    @Operation(summary = "Registrar curso")
    public ResponseEntity<CourseDto> create(
            @Valid @RequestBody CourseRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.save(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar curso")
    public ResponseEntity<CourseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequestDto request) {
        return service.update(id, request)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Curso no encontrado con id: " + id
                    )
                );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar curso")
    public ResponseEntity<CourseDto> delete(@PathVariable Long id) {
        return service.delete(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Curso no encontrado con id: " + id
                    )
                );
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restaurar curso")
    public ResponseEntity<CourseDto> restore(@PathVariable Long id) {
        return service.restore(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Curso no encontrado con id: " + id
                    )
                );
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Listar cursos eliminados")
    public ResponseEntity<List<CourseDto>> findAllDeleted() {
        return ResponseEntity.ok(service.findAllDeleted());
    }
}
