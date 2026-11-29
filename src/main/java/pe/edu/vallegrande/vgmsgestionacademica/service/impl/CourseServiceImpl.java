
package pe.edu.vallegrande.vgmsgestionacademica.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.vallegrande.vgmsgestionacademica.dto.course.CourseDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.course.CourseRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.model.Course;
import pe.edu.vallegrande.vgmsgestionacademica.model.Grade;
import pe.edu.vallegrande.vgmsgestionacademica.repository.CourseRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.GradeRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.TeacherRepository;
import pe.edu.vallegrande.vgmsgestionacademica.service.CourseService;
import pe.edu.vallegrande.vgmsgestionacademica.util.EntityStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository repository;
    private final GradeRepository gradeRepo;
    private final TeacherRepository teacherRepo;

    @Override
    @Transactional(readOnly = true)
    public List<CourseDto> findAll() {
        return repository.findAll().stream()
                .filter(course ->
                        !EntityStatus.DELETED.equals(course.getStatus()))
                .map(CourseDto::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDto> findAllActive() {
        return repository.findByStatus(EntityStatus.ACTIVE).stream()
                .map(CourseDto::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDto> findByLevel(String level) {
        return repository.findByLevelAndStatus(
                        level.toUpperCase(),
                        EntityStatus.ACTIVE
                )
                .stream()
                .map(CourseDto::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CourseDto> findById(Long id) {
        return repository.findById(id)
                .map(CourseDto::from);
    }

    @Override
    public CourseDto save(CourseRequestDto request) {
        Course course = toEntity(request);
        course.setStatus(EntityStatus.ACTIVE);

        return CourseDto.from(repository.save(course));
    }

    @Override
    public Optional<CourseDto> update(
            Long id,
            CourseRequestDto request) {

        return repository.findById(id).map(course -> {

            course.setCode(request.getCode());
            course.setName(request.getName());
            course.setDescription(request.getDescription());
            course.setLevel(request.getLevel());
            course.setWeeklyHours(request.getWeeklyHours());

            course.setTeacher(resolveTeacher(request.getTeacherId()));
            course.setGrades(resolveGrades(request.getGradeIds()));

            return CourseDto.from(repository.save(course));
        });
    }

    @Override
    public Optional<CourseDto> delete(Long id) {
        return repository.findById(id).map(course -> {
            course.setStatus(EntityStatus.DELETED);
            return CourseDto.from(repository.save(course));
        });
    }

    @Override
    public Optional<CourseDto> restore(Long id) {
        return repository.findById(id).map(course -> {
            course.setStatus(EntityStatus.ACTIVE);
            return CourseDto.from(repository.save(course));
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDto> findAllDeleted() {
        return repository.findByStatus(EntityStatus.DELETED).stream()
                .map(CourseDto::from)
                .collect(Collectors.toList());
    }

    private Course toEntity(CourseRequestDto request) {
        Course course = new Course();

        course.setCode(request.getCode());
        course.setName(request.getName());
        course.setDescription(request.getDescription());
        course.setLevel(request.getLevel());
        course.setWeeklyHours(request.getWeeklyHours());
        course.setTeacher(resolveTeacher(request.getTeacherId()));
        course.setGrades(resolveGrades(request.getGradeIds()));

        return course;
    }

    private pe.edu.vallegrande.vgmsgestionacademica.model.Teacher
    resolveTeacher(Long teacherId) {

        if (teacherId == null) {
            return null;
        }

        return teacherRepo.findById(teacherId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Profesor no encontrado: " + teacherId
                        )
                );
    }

    private List<Grade> resolveGrades(List<Long> ids) {

        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }

        List<Grade> grades = gradeRepo.findAllById(ids);

        if (grades.size() != ids.stream().distinct().count()) {
            throw new ResourceNotFoundException(
                    "Uno o más grados seleccionados no existen"
            );
        }

        return grades;
    }
}
