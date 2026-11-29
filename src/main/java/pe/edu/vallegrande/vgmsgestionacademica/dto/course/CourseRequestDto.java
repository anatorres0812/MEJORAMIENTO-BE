
package pe.edu.vallegrande.vgmsgestionacademica.dto.course;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseRequestDto {

    @NotBlank(message = "El código es obligatorio")
    @JsonProperty("codigo")
    @JsonAlias("code")
    private String code;

    @NotBlank(message = "El nombre del curso es obligatorio")
    @JsonProperty("nombre")
    @JsonAlias("name")
    private String name;

    private String description;

    @NotBlank(message = "El nivel educativo es obligatorio")
    @JsonProperty("nivel")
    @JsonAlias("level")
    private String level;

    @Positive(message = "Las horas semanales deben ser mayores que cero")
    @JsonProperty("horasSemanales")
    @JsonAlias("weeklyHours")
    private Integer weeklyHours;

    @JsonProperty("profesorId")
    @JsonAlias("teacherId")
    private Long teacherId;

    @JsonProperty("gradoIds")
    @JsonAlias("gradeIds")
    private List<Long> gradeIds;
}
