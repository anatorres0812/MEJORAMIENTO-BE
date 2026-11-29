
package pe.edu.vallegrande.vgmsgestionacademica.service;

import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentDto;
import pe.edu.vallegrande.vgmsgestionacademica.model.Enrollment;
import pe.edu.vallegrande.vgmsgestionacademica.repository.EnrollmentRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.StudentRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.GradeRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.SectionRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.PeriodRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.impl.EnrollmentServiceImpl;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    EnrollmentRepository repository;

    @Mock
    StudentRepository studentRepo;

    @Mock
    GradeRepository gradeRepo;

    @Mock
    SectionRepository sectionRepo;

    @Mock
    PeriodRepository periodRepo;

    @Mock
    AuditLogService auditLogService;

    @InjectMocks
    EnrollmentServiceImpl enrollmentService;

    @Test
    void findAllActive_excludes_deleted() {

        Enrollment enrollment = new Enrollment();
        enrollment.setStatus(EntityStatus.ENROLLED);

        when(repository.findByStatusNot(EntityStatus.DELETED))
                .thenReturn(List.of(enrollment));

        List<EnrollmentDto> result =
                enrollmentService.findAllActive();

        assertThat(result).hasSize(1);
    }

    @Test
    void findById_nonexistent_returns_empty() {

        when(repository.findById(999L))
                .thenReturn(Optional.empty());

        Optional<EnrollmentDto> result =
                enrollmentService.findById(999L);

        assertThat(result).isEmpty();
    }
}
