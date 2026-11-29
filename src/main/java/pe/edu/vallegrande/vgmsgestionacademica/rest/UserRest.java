package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.model.User;
import pe.edu.vallegrande.vgmsgestionacademica.service.UserService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestion de usuarios y autenticacion")
public class UserRest {

    private final UserService service;

    @PostMapping("/synchronize")
    @Operation(summary = "Sincronizar usuarios de todos los estudiantes y profesores")
    public ResponseEntity<Map<String, Object>> synchronize() {
        return ResponseEntity.ok(service.synchronize());
    }

    @GetMapping
    @Operation(summary = "Listar todos los usuarios")
    public ResponseEntity<List<User>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuario por ID")
    public ResponseEntity<User> findById(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
    }

    @PostMapping
    @Operation(summary = "Crear usuario")
    public ResponseEntity<User> create(@Valid @RequestBody User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(user));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario")
    public ResponseEntity<User> update(@PathVariable Long id,
                                              @Valid @RequestBody User user) {
        return service.update(id, user).map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
    }

    @PatchMapping("/{id}/desactivate")
    @Operation(summary = "Desactivate usuario")
    public ResponseEntity<User> deactivate(@PathVariable Long id) {
        return service.deactivate(id).map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Activar usuario")
    public ResponseEntity<User> activate(@PathVariable Long id) {
        return service.activate(id).map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
    }
}

