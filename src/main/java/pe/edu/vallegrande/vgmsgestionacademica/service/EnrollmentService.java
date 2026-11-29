package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentRequestDto;

import java.util.List;
import java.util.Optional;

/**
 * Enrollment lifecycle: CRUD and business-rule enforcement.
 * Enforces the rule that a student may have at most one active enrollment
 * per academic year. File operations live in {@link EnrollmentFileService}.
 */
public interface EnrollmentService {

    List<EnrollmentDto> findAllActive();
    List<EnrollmentDto> findByPeriod(Long periodId);
    List<EnrollmentDto> findByStudent(Long studentId);
    List<EnrollmentDto> findByYear(Integer year);
    Optional<EnrollmentDto> findById(Long id);
    EnrollmentDto save(EnrollmentRequestDto request);
    Optional<EnrollmentDto> update(Long id, EnrollmentRequestDto request);
    Optional<EnrollmentDto> delete(Long id);
    Optional<EnrollmentDto> restore(Long id);
    List<EnrollmentDto> findAllDeleted();
}
