
package pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentRequestDto {

    @JsonAlias("estudianteId")
    private Long studentId;

    @JsonAlias("nivelEducativo")
    private String educationLevel;

    @JsonAlias("gradoId")
    private Long gradeId;

    @JsonAlias("seccionId")
    private Long sectionId;

    @JsonAlias("periodoId")
    private Long periodId;

    @JsonAlias("anioAcademico")
    private Integer academicYear;

    @JsonAlias("fechaMatricula")
    private String enrollmentDate;

    @JsonAlias("estado")
    private String status;

    @JsonAlias("dniApoderado")
    private String guardianDni;

    @JsonAlias("nombresApoderado")
    private String guardianFirstName;

    @JsonAlias("apellidosApoderado")
    private String guardianLastName;

    @JsonAlias("parentescoApoderado")
    private String guardianRelationship;

    @JsonAlias("telefonoApoderado")
    private String guardianPhone;
}
