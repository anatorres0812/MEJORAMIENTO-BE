package pe.edu.vallegrande.vgmsgestionacademica.service;

import java.util.Map;

/**
 * Unified authentication for all three user types.
 * Accepts a role discriminator (ESTUDIANTE, PROFESOR, ADMINISTRADOR) and
 * delegates to the appropriate credential-check logic without exposing the
 * individual repositories to the controller.
 */
public interface LoginService {
    Map<String, Object> login(String username, String password, String role, String educationLevel);
}
