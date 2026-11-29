
package pe.edu.vallegrande.vgmsgestionacademica.dto.score;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import pe.edu.vallegrande.vgmsgestionacademica.model.Score;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScoreDto {

    private Long id;

    // Matrícula
    private Long enrollmentId;

    // Estudiante
    private Long studentId;
    private String studentName;
    private String studentCode;

    // Competencia
    private Long competencyId;
    private String competencyName;

    // Curso
    private Long courseId;
    private String courseName;
    private String educationLevel;

    // Grado y sección
    @JsonProperty("gradoId")
    private Long gradeId;

    @JsonProperty("seccionId")
    private Long sectionId;

    // Periodo
    @JsonProperty("periodoId")
    private Long periodId;

    private String periodName;

    // Profesor
    @JsonProperty("profesorId")
    private Long teacherId;

    // Datos de la calificación
    private String score;
    private String notes;
    private String registrationDate;
    private String status;

    // =====================================================
    // CONVERTIR SCORE A DTO
    // =====================================================

    public static ScoreDto from(Score score) {

        if (score == null) {
            return null;
        }

        ScoreDtoBuilder builder = ScoreDto.builder()
                .id(score.getId())
                .score(score.getScore())
                .notes(score.getNotes())
                .registrationDate(score.getRegistrationDate())
                .status(score.getStatus());

        applyEnrollmentFields(builder, score);
        applyRelationFields(builder, score);

        return builder.build();
    }

    // =====================================================
    // DATOS DE MATRÍCULA, ESTUDIANTE, GRADO Y SECCIÓN
    // =====================================================

    private static void applyEnrollmentFields(
            ScoreDtoBuilder builder,
            Score score) {

        var enrollment = score.getEnrollment();

        if (enrollment == null) {
            return;
        }

        builder.enrollmentId(enrollment.getId());

        // Datos del estudiante
        var student = enrollment.getStudent();

        if (student != null) {

            builder.studentId(student.getId());

            builder.studentName(
                    (student.getFirstName() != null
                            ? student.getFirstName() : "")
                    + " "
                    + (student.getLastName() != null
                            ? student.getLastName() : "")
            );

            builder.studentCode(student.getStudentCode());
        }

        // Datos de sección
        var section = enrollment.getSection();

        if (section != null) {

            builder.sectionId(section.getId());

            // Datos del grado mediante Section
            var grade = section.getGrade();

            if (grade != null) {

                builder.gradeId(grade.getId());
                builder.educationLevel(grade.getLevel());
            }
        }
    }

    // =====================================================
    // COMPETENCIA, CURSO, PERIODO Y PROFESOR
    // =====================================================

    private static void applyRelationFields(
            ScoreDtoBuilder builder,
            Score score) {

        if (score.getCompetency() != null) {

            builder.competencyId(score.getCompetency().getId());
            builder.competencyName(score.getCompetency().getName());
        }

        if (score.getCourse() != null) {

            builder.courseId(score.getCourse().getId());
            builder.courseName(score.getCourse().getName());
        }

        if (score.getPeriod() != null) {

            builder.periodId(score.getPeriod().getId());
            builder.periodName(score.getPeriod().getName());
        }

        if (score.getTeacher() != null) {

            builder.teacherId(score.getTeacher().getId());
        }
    }
}
