
package pe.edu.vallegrande.vgmsgestionacademica.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.vallegrande.vgmsgestionacademica.model.Period;
import pe.edu.vallegrande.vgmsgestionacademica.repository.PeriodRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.PeriodService;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class PeriodServiceImpl implements PeriodService {

    private final PeriodRepository repository;

    private static final String INACTIVE = "INACTIVO";

    @Override
    @Transactional(readOnly = true)
    public List<Period> findAll() {
        return repository.findAll().stream()
                .filter(p -> !EntityStatus.DELETED.equals(p.getStatus()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Period> findAllActive() {
        return repository.findByStatus(EntityStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Period> findById(Long id) {
        return repository.findById(id)
                .filter(p -> !EntityStatus.DELETED.equals(p.getStatus()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Period> findActive() {
        return repository.findFirstByStatusOrderByAcademicYearDesc(
                EntityStatus.ACTIVE
        );
    }

    @Override
    public Period save(Period period) {
        validarFechas(period);

        boolean activar = EntityStatus.ACTIVE.equalsIgnoreCase(
                period.getStatus()
        );

        if (activar) {
            desactivarOtrosPeriodos(null);
            period.setStatus(EntityStatus.ACTIVE);
        } else {
            period.setStatus(INACTIVE);
        }

        period.setId(null);

        return repository.save(period);
    }

    @Override
    public Optional<Period> update(Long id, Period period) {
        validarFechas(period);

        return repository.findById(id)
                .filter(p -> !EntityStatus.DELETED.equals(p.getStatus()))
                .map(existing -> {

                    existing.setName(period.getName().trim());
                    existing.setAcademicYear(period.getAcademicYear());
                    existing.setStartDate(period.getStartDate());
                    existing.setEndDate(period.getEndDate());

                    boolean activar = EntityStatus.ACTIVE.equalsIgnoreCase(
                            period.getStatus()
                    );

                    if (activar) {
                        desactivarOtrosPeriodos(id);
                        existing.setStatus(EntityStatus.ACTIVE);
                    } else {
                        existing.setStatus(INACTIVE);
                    }

                    return repository.save(existing);
                });
    }

    @Override
    public Optional<Period> activate(Long id) {
        return repository.findById(id)
                .filter(p -> !EntityStatus.DELETED.equals(p.getStatus()))
                .map(selected -> {

                    desactivarOtrosPeriodos(id);

                    selected.setStatus(EntityStatus.ACTIVE);

                    return repository.save(selected);
                });
    }

    @Override
    public Optional<Period> delete(Long id) {
        return repository.findById(id)
                .filter(p -> !EntityStatus.DELETED.equals(p.getStatus()))
                .map(period -> {
                    period.setStatus(EntityStatus.DELETED);
                    return repository.save(period);
                });
    }

    @Override
    public Optional<Period> restore(Long id) {
        return repository.findById(id)
                .filter(p -> EntityStatus.DELETED.equals(p.getStatus()))
                .map(period -> {
                    // Se restaura como inactivo.
                    // El usuario puede activarlo después.
                    period.setStatus(INACTIVE);
                    return repository.save(period);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<Period> findAllDeleted() {
        return repository.findByStatus(EntityStatus.DELETED);
    }

    private void desactivarOtrosPeriodos(Long idExcluir) {
        List<Period> activos = repository.findByStatus(
                EntityStatus.ACTIVE
        );

        activos.stream()
                .filter(p -> idExcluir == null || !p.getId().equals(idExcluir))
                .forEach(p -> p.setStatus(INACTIVE));

        repository.saveAll(activos);
    }

    private void validarFechas(Period period) {
        if (period.getStartDate() == null || period.getEndDate() == null) {
            throw new IllegalArgumentException(
                    "Las fechas de inicio y fin son obligatorias."
            );
        }

        if (period.getEndDate().isBefore(period.getStartDate())) {
            throw new IllegalArgumentException(
                    "La fecha de fin no puede ser anterior a la fecha de inicio."
            );
        }

        if (period.getName() == null || period.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del periodo es obligatorio."
            );
        }
    }
}
