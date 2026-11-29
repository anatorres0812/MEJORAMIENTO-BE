
package pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.vallegrande.vgmsgestionacademica.model.Enrollment;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollmentDto {

    private Long id;

    private Long studentId;
    private String studentCode;
    private String studentFirstName;
    private String studentLastName;
    private String studentDni;
    private String studentBirthDate;
    private String studentGender;

    private String educationLevel;

    @JsonProperty("gradoId")
    private Long gradeId;

    private String gradeName;

    @JsonProperty("seccionId")
    private Long sectionId;

    private String sectionName;

    @JsonProperty("periodoId")
    private Long periodId;

    private String periodName;

    private Integer academicYear;

    private String enrollmentDate;
    private String status;

    private String guardianDni;
    private String guardianFirstName;
    private String guardianLastName;
    private String guardianRelationship;
    private String guardianPhone;

    public static EnrollmentDto from(Enrollment source) {

        if (source == null) {
            return null;
        }

        EnrollmentDtoBuilder dto = EnrollmentDto.builder()
                .id(source.getId())
                .enrollmentDate(
                        source.getEnrollmentDate() == null
                                ? null
                                : source.getEnrollmentDate().toString()
                )
                .status(source.getStatus());

        // Datos del estudiante
        if (source.getStudent() != null) {
            var student = source.getStudent();

            dto.studentId(student.getId())
                    .studentCode(student.getStudentCode())
                    .studentFirstName(student.getFirstName())
                    .studentLastName(student.getLastName())
                    .studentDni(student.getDocumentNumber())
                    .studentBirthDate(
                            student.getBirthDate() == null
                                    ? null
                                    : student.getBirthDate().toString()
                    )
                    .studentGender(student.getGender());
        }

        // Datos académicos obtenidos de la sección seleccionada
        if (source.getSection() != null) {
            var section = source.getSection();

            dto.sectionId(section.getId())
                    .sectionName(section.getName());

            // Grado y nivel
            if (section.getGrade() != null) {
                var grade = section.getGrade();

                dto.gradeId(grade.getId())
                        .gradeName(grade.getName())
                        .educationLevel(grade.getLevel());
            }

            // Período y año académico
            if (section.getAcademicPeriod() != null) {
                var period = section.getAcademicPeriod();

                dto.periodId(period.getId())
                        .periodName(period.getName())
                        .academicYear(period.getAcademicYear());
            }
        }

        return dto.build();
    }
}
