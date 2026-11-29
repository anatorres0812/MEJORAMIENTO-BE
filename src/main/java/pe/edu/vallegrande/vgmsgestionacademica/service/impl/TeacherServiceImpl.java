
package pe.edu.vallegrande.vgmsgestionacademica.service.impl;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import pe.edu.vallegrande.vgmsgestionacademica.model.Teacher;
import pe.edu.vallegrande.vgmsgestionacademica.repository.TeacherRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.TeacherService;
import pe.edu.vallegrande.vgmsgestionacademica.service.UserTeacherSyncService;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;
import pe.edu.vallegrande.vgmsgestionacademica.util.PersonValidator;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository repository;
    private final UserTeacherSyncService userSync;

    // =========================================================
    // LISTAR PROFESORES
    // =========================================================

    @Override
    public List<Teacher> findAll() {
        return repository.findByStatusNot(EntityStatus.DELETED);
    }

    @Override
    public List<Teacher> findAllActive() {
        return repository.findByStatus(EntityStatus.ACTIVE);
    }

    @Override
    public List<Teacher> findAllInactive() {
        return repository.findByStatus(EntityStatus.INACTIVE);
    }

    @Override
    public List<Teacher> findAllDeleted() {
        return repository.findByStatus(EntityStatus.DELETED);
    }

    // =========================================================
    // BUSCAR PROFESOR
    // =========================================================

    @Override
    public Optional<Teacher> findById(Long id) {
        return repository.findById(id);
    }

    // =========================================================
    // REGISTRAR PROFESOR
    // =========================================================

    @Override
    public Teacher save(Teacher teacher) {

        validateTeacher(teacher);

        if (!StringUtils.hasText(teacher.getStatus())) {
            teacher.setStatus(EntityStatus.ACTIVE);
        }

        try {

            Teacher saved = repository.save(teacher);

            // Sincronizar la cuenta de usuario del profesor.
            if (StringUtils.hasText(saved.getEmail())) {
                userSync.synchronize(saved);
            }

            return saved;

        } catch (DataIntegrityViolationException e) {

            if (e.getMessage() != null &&
                e.getMessage().contains("document_number")) {

                throw new IllegalStateException(
                    "Ya existe un profesor con el número de documento: "
                    + teacher.getDocumentNumber()
                );
            }

            throw e;
        }
    }

    // =========================================================
    // ACTUALIZAR PROFESOR
    // =========================================================

    @Override
    public Optional<Teacher> update(Long id, Teacher teacher) {

        validateTeacher(teacher);

        return repository.findById(id).map(existing -> {

            String previousEmail = existing.getEmail();

            existing.setDocumentType(teacher.getDocumentType());
            existing.setDocumentNumber(teacher.getDocumentNumber());
            existing.setFirstName(teacher.getFirstName());
            existing.setLastName(teacher.getLastName());
            existing.setSpecialty(teacher.getSpecialty());
            existing.setLevel(teacher.getLevel());
            existing.setPhone(teacher.getPhone());
            existing.setEmail(teacher.getEmail());
            existing.setHireDate(teacher.getHireDate());

            Teacher saved = repository.save(existing);

            // Actualizar la cuenta de usuario asociada.
            if (StringUtils.hasText(saved.getEmail())) {
                userSync.updateUsername(previousEmail, saved);
            }

            return saved;
        });
    }

    // =========================================================
    // ELIMINACIÓN LÓGICA
    // =========================================================

    @Override
    public Optional<Teacher> delete(Long id) {

        return repository.findById(id).map(existing -> {

            existing.setStatus(EntityStatus.DELETED);

            // deletedAt es @Transient en Teacher.
            // No se intenta guardar una columna inexistente.

            userSync.deactivate(existing);

            return repository.save(existing);
        });
    }

    // =========================================================
    // RESTAURAR PROFESOR
    // =========================================================

    @Override
    public Optional<Teacher> restore(Long id) {

        return repository.findById(id).map(existing -> {

            existing.setStatus(EntityStatus.ACTIVE);

            // restoredAt es @Transient en Teacher.
            // La restauración se refleja mediante el estado.

            userSync.reactivate(existing);

            return repository.save(existing);
        });
    }

    // =========================================================
    // VALIDACIONES
    // =========================================================

    private void validateTeacher(Teacher teacher) {

        if (teacher == null) {
            throw new IllegalArgumentException(
                "Los datos del profesor son obligatorios."
            );
        }

        if (!StringUtils.hasText(teacher.getDocumentType())) {
            throw new IllegalArgumentException(
                "El tipo de documento es obligatorio."
            );
        }

        if (!StringUtils.hasText(teacher.getDocumentNumber())) {
            throw new IllegalArgumentException(
                "El número de documento es obligatorio."
            );
        }

        if (!StringUtils.hasText(teacher.getFirstName())) {
            throw new IllegalArgumentException(
                "Los nombres del profesor son obligatorios."
            );
        }

        if (!StringUtils.hasText(teacher.getLastName())) {
            throw new IllegalArgumentException(
                "Los apellidos del profesor son obligatorios."
            );
        }

        PersonValidator.validateEmail(teacher.getEmail());

        PersonValidator.validateDocument(
            teacher.getDocumentType(),
            teacher.getDocumentNumber()
        );

        PersonValidator.validatePhone(teacher.getPhone());

        validateHireDate(teacher.getHireDate());
    }

    // =========================================================
    // VALIDAR FECHA DE CONTRATACIÓN
    // =========================================================

    private void validateHireDate(LocalDate date) {

        if (date == null) {
            return;
        }

        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "La fecha de contratación no puede ser una fecha futura."
            );
        }
    }
}
