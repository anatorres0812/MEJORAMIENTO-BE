package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.model.User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * User account lifecycle and synchronisation operations.
 * Provides CRUD for User records and a bulk synchronise operation that
 * creates or updates User accounts for all active students and teachers.
 */public interface UserService {
    List<User> findAll();
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    User save(User user);
    Optional<User> update(Long id, User user);
    Optional<User> deactivate(Long id);
    Optional<User> activate(Long id);
    Map<String, Object> synchronize();
}

