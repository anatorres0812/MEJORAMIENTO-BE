
package pe.edu.vallegrande.vgmsgestionacademica.dto.student;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import pe.edu.vallegrande.vgmsgestionacademica.model.Student;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDto {

    private Long id;

    // =========================================
    // DATOS DEL ESTUDIANTE
    // =========================================

    private String studentCode;
    private String documentType;
    private String documentNumber;
    private String firstName;
    private String lastName;
    private String birthDate;
    private String gender;
    private String status;

    // =========================================
    // DATOS DEL APODERADO
    // =========================================

    private String guardianDocumentNumber;
    private String guardianFirstName;
    private String guardianLastName;
    private String guardianName;
    private String guardianPhone;
    private String guardianRelation;

    // =========================================
    // INFORMACIÓN ACADÉMICA
    // =========================================

    private String educationLevel;

    private Long gradeId;
    private String gradeName;

    private Long sectionId;
    private String sectionName;

    // =========================================
    // CONVERSIÓN DE STUDENT A STUDENT DTO
    // =========================================

    public static StudentDto from(Student student) {

        if (student == null) {
            return null;
        }

        StudentDto.StudentDtoBuilder dto = StudentDto.builder()

                // Datos del estudiante
                .id(student.getId())
                .studentCode(student.getStudentCode())
                .documentType(student.getDocumentType())
                .documentNumber(student.getDocumentNumber())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .birthDate(
                        student.getBirthDate() != null
                                ? student.getBirthDate().toString()
                                : null
                )
                .gender(student.getGender())
                .status(student.getStatus())

                // Datos del apoderado
                .guardianName(student.getGuardianName())
                .guardianPhone(student.getGuardianPhone())
                .guardianRelation(student.getGuardianRelation())

                // Información académica
                .educationLevel(student.getEducationLevel());

        // Grado
        if (student.getGrade() != null) {
            dto.gradeId(student.getGrade().getId())
                    .gradeName(student.getGrade().getName());
        }

        // Sección
        if (student.getSection() != null) {
            dto.sectionId(student.getSection().getId())
                    .sectionName(student.getSection().getName());
        }

        return dto.build();
    }
}
