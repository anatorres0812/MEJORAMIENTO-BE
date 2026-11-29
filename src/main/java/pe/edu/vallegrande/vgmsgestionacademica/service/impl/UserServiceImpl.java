package pe.edu.vallegrande.vgmsgestionacademica.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.vallegrande.vgmsgestionacademica.model.User;
import pe.edu.vallegrande.vgmsgestionacademica.repository.UserRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.UserService;
import pe.edu.vallegrande.vgmsgestionacademica.service.UserSyncService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository  repository;
    private final UserSyncService userSyncService;

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return repository.findByUsername(username);
    }

    @Override
    public User save(User user) {
        if (user.getActive() == null) user.setActive(true);
        return repository.save(user);
    }

    @Override
    public Optional<User> update(Long id, User user) {
        return repository.findById(id).map(existing -> {
            existing.setFirstName(user.getFirstName());
            existing.setLastName(user.getLastName());
            existing.setEmail(user.getEmail());
            existing.setRole(user.getRole());
            return repository.save(existing);
        });
    }

    @Override
    public Optional<User> deactivate(Long id) {
        return repository.findById(id).map(existing -> {
            existing.setActive(false);
            return repository.save(existing);
        });
    }

    @Override
    public Optional<User> activate(Long id) {
        return repository.findById(id).map(existing -> {
            existing.setActive(true);
            return repository.save(existing);
        });
    }

    @Override
    public Map<String, Object> synchronize() {
        return userSyncService.synchronize();
    }
}
