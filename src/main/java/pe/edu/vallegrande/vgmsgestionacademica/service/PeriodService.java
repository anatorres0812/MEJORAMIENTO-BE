
package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.model.Period;

import java.util.List;
import java.util.Optional;

public interface PeriodService {

    List<Period> findAll();

    List<Period> findAllActive();

    Optional<Period> findById(Long id);

    Optional<Period> findActive();

    Period save(Period period);

    Optional<Period> update(Long id, Period period);

    Optional<Period> activate(Long id);

    Optional<Period> delete(Long id);

    Optional<Period> restore(Long id);

    List<Period> findAllDeleted();
}
