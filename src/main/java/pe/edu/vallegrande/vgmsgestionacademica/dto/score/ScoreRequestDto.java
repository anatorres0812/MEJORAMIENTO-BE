package pe.edu.vallegrande.vgmsgestionacademica.dto.score;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating or updating a Score. The frontend sends plain
 * entity ids; the service resolves them to JPA entities so the controller
 * never touches the repository layer directly.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScoreRequestDto {
    private Long enrollmentId;
    private Long competencyId;
    private Long courseId;
    private Long periodId;
    private Long teacherId;            // opcional
    private String score;
    private String notes;              // opcional
    private String registrationDate;   // opcional, se puede generar en backend
}
