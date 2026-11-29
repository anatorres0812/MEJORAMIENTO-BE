package pe.edu.vallegrande.vgmsgestionacademica.service;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.vallegrande.vgmsgestionacademica.model.Student;
import pe.edu.vallegrande.vgmsgestionacademica.repository.StudentRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.GradeRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.SectionRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.impl.StudentServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock StudentRepository studentRepository;
    @Mock GradeRepository gradeRepository;
    @Mock SectionRepository sectionRepository;
    @Mock FileImportService fileImportService;

    @InjectMocks
    StudentServiceImpl service;

    @Test
    void findAllActive_returns_only_active() {
        Student active = new Student();
        active.setStatus(EntityStatus.ACTIVE);
        when(studentRepository.findByStatus(EntityStatus.ACTIVE)).thenReturn(List.of(active));

        var result = service.findAllActive();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(EntityStatus.ACTIVE);
    }

    @Test
    void findById_nonexistent_returns_empty() {
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        var result = service.findById(999L);

        assertThat(result).isEmpty();
    }
}

