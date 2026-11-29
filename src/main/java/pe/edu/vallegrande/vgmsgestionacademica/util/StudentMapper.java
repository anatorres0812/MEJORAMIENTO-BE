
package pe.edu.vallegrande.vgmsgestionacademica.util;

import org.springframework.util.StringUtils;

import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.model.Grade;
import pe.edu.vallegrande.vgmsgestionacademica.model.Section;
import pe.edu.vallegrande.vgmsgestionacademica.model.Student;
import pe.edu.vallegrande.vgmsgestionacademica.repository.GradeRepository;
import pe.edu.vallegrande.vgmsgestionacademica.repository.SectionRepository;

public final class StudentMapper {

    private StudentMapper() {
    }

    public static void applyRequest(
            Student student,
            StudentRequestDto request,
            GradeRepository gradeRepository,
            SectionRepository sectionRepository) {

        if (student == null || request == null) {
            throw new IllegalArgumentException(
                    "El estudiante y la solicitud son obligatorios."
            );
        }

        applyPersonalData(student, request);
        applyGuardianData(student, request);
        applyAcademicAssignment(
                student,
                request,
                gradeRepository,
                sectionRepository
        );
    }

    // =====================================================
    // DATOS PERSONALES DEL ESTUDIANTE
    // =====================================================

    private static void applyPersonalData(
            Student student,
            StudentRequestDto request) {

        if (StringUtils.hasText(request.getStudentCode())) {
            student.setStudentCode(request.getStudentCode().trim());
        }

        if (StringUtils.hasText(request.getDocumentType())) {
            student.setDocumentType(request.getDocumentType().trim());
        }

        if (StringUtils.hasText(request.getDocumentNumber())) {
            student.setDocumentNumber(request.getDocumentNumber().trim());
        }

        if (StringUtils.hasText(request.getFirstName())) {
            student.setFirstName(request.getFirstName().trim());
        }

        if (StringUtils.hasText(request.getLastName())) {
            student.setLastName(request.getLastName().trim());
        }

        if (StringUtils.hasText(request.getBirthDate())) {
            student.setBirthDate(
                    DateUtil.parseFlexible(request.getBirthDate())
            );
        }

        if (StringUtils.hasText(request.getGender())) {
            student.setGender(request.getGender().trim());
        }
    }

    // =====================================================
    // DATOS TRANSITORIOS DEL APODERADO
    // =====================================================

    private static void applyGuardianData(
            Student student,
            StudentRequestDto request) {

        boolean hasGuardianName =
                StringUtils.hasText(request.getGuardianFirstName())
                || StringUtils.hasText(request.getGuardianLastName());

        if (hasGuardianName) {

            String firstName = request.getGuardianFirstName() == null
                    ? ""
                    : request.getGuardianFirstName().trim();

            String lastName = request.getGuardianLastName() == null
                    ? ""
                    : request.getGuardianLastName().trim();

            student.setGuardianName(
                    (firstName + " " + lastName).trim()
            );
        }

        if (StringUtils.hasText(request.getGuardianPhone())) {
            student.setGuardianPhone(
                    request.getGuardianPhone().trim()
            );
        }

        if (StringUtils.hasText(request.getGuardianRelationship())) {
            student.setGuardianRelation(
                    request.getGuardianRelationship().trim()
            );
        }
    }

    // =====================================================
    // ASIGNACIÓN ACADÉMICA TRANSITORIA
    // =====================================================

    private static void applyAcademicAssignment(
            Student student,
            StudentRequestDto request,
            GradeRepository gradeRepository,
            SectionRepository sectionRepository) {

        if (StringUtils.hasText(request.getEducationLevel())) {
            student.setEducationLevel(
                    request.getEducationLevel().trim()
            );
        }

        if (request.getGradeId() != null) {

            Grade grade = gradeRepository.findById(request.getGradeId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Grado no encontrado con id: "
                                            + request.getGradeId()
                            )
                    );

            student.setGrade(grade);
        }

        if (request.getSectionId() != null) {

            Section section = sectionRepository.findById(
                    request.getSectionId()
            ).orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Sección no encontrada con id: "
                                    + request.getSectionId()
                    )
            );

            student.setSection(section);
        }
    }
}
