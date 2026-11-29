package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import pe.edu.vallegrande.vgmsgestionacademica.service.LoginService;


@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Login", description = "Autenticacion de usuarios")
public class LoginRest {

    private final LoginService service;

    @PostMapping("/login")
    @Operation(summary = "Login unificado para ADMINISTRADOR, PROFESOR y ESTUDIANTE")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        Map<String, Object> result = service.login(
                request.username, request.password,
                request.role, request.educationLevel);
        return ResponseEntity.ok(result);
    }

    public static class LoginRequest {
        public String username;
        public String password;
        public String role;
        public String educationLevel;
    }
}
