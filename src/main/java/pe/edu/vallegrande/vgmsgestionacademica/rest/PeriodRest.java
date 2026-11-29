
package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.model.Period;
import pe.edu.vallegrande.vgmsgestionacademica.service.PeriodService;

import java.util.List;

@RestController
@RequestMapping("/api/periodos")
@RequiredArgsConstructor
@Tag(name = "Periodos", description = "Gestión de periodos académicos")
public class PeriodRest {

    private final PeriodService service;

    @GetMapping
    @Operation(summary = "Listar todos los periodos")
    public ResponseEntity<List<Period>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar periodos activos")
    public ResponseEntity<List<Period>> findAllActive() {
        return ResponseEntity.ok(service.findAllActive());
    }

    @GetMapping("/activo")
    @Operation(summary = "Obtener el periodo activo")
    public ResponseEntity<Period> findActive() {
        return service.findActive()
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Periodo activo no encontrado"
                        )
                );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar periodo por ID")
    public ResponseEntity<Period> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Periodo no encontrado con id: " + id
                        )
                );
    }

    @PostMapping
    @Operation(summary = "Crear periodo")
    public ResponseEntity<Period> create(
            @Valid @RequestBody Period period
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.save(period));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar periodo")
    public ResponseEntity<Period> update(
            @PathVariable Long id,
            @Valid @RequestBody Period period
    ) {
        return service.update(id, period)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Periodo no encontrado con id: " + id
                        )
                );
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Activar periodo")
    public ResponseEntity<Period> activate(@PathVariable Long id) {
        return service.activate(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Periodo no encontrado con id: " + id
                        )
                );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar periodo")
    public ResponseEntity<Period> delete(@PathVariable Long id) {
        return service.delete(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Periodo no encontrado con id: " + id
                        )
                );
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restaurar periodo")
    public ResponseEntity<Period> restore(@PathVariable Long id) {
        return service.restore(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Periodo eliminado no encontrado con id: " + id
                        )
                );
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Listar periodos eliminados")
    public ResponseEntity<List<Period>> findAllDeleted() {
        return ResponseEntity.ok(service.findAllDeleted());
    }
}
