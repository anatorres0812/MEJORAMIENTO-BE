package pe.edu.vallegrande.vgmsgestionacademica.service.impl;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.vallegrande.vgmsgestionacademica.model.Grade;
import pe.edu.vallegrande.vgmsgestionacademica.repository.GradeRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.GradeService;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class GradeServiceImpl implements GradeService {

    private final GradeRepository repository;

    @Override
    public List<Grade> findAll() { return repository.findAll().stream().filter(g -> !EntityStatus.DELETED.equals(g.getStatus())).toList(); }

    @Override
    public List<Grade> findAllActive() { return repository.findByStatus(EntityStatus.ACTIVE); }

    @Override
    public List<Grade> findByLevel(String level) { return repository.findByLevelAndStatus(level, EntityStatus.ACTIVE); }

    @Override
    public Optional<Grade> findById(Long id) { return repository.findById(id); }

    @Override
    public Grade save(Grade grade) {
        if (grade.getStatus() == null) grade.setStatus(EntityStatus.ACTIVE);
        return repository.save(grade);
    }

    @Override
    public Optional<Grade> update(Long id, Grade grade) {
        return repository.findById(id).map(g -> {
            g.setName(grade.getName());
            g.setLevel(grade.getLevel());
            g.setSortOrder(grade.getSortOrder());
            g.setDescription(grade.getDescription());
            return repository.save(g);
        });
    }

    @Override
    public Optional<Grade> delete(Long id) {
        return repository.findById(id).map(g -> { g.setStatus(EntityStatus.DELETED); return repository.save(g); });
    }

    @Override
    public Optional<Grade> restore(Long id) {
        return repository.findById(id).map(g -> { g.setStatus(EntityStatus.ACTIVE); return repository.save(g); });
    }

    @Override
    public List<Grade> findAllDeleted() {
        return repository.findByStatus(EntityStatus.DELETED);
    }
}
