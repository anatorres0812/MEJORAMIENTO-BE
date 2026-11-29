
package pe.edu.vallegrande.vgmsgestionacademica.dto.competency;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompetencyRequestDto {

    @NotBlank(message = "El código de la competencia es obligatorio.")
    @Size(max = 20, message = "El código no puede superar 20 caracteres.")
    @JsonAlias("codigo")
    private String code;

    @NotBlank(message = "El nombre de la competencia es obligatorio.")
    @Size(max = 200, message = "El nombre no puede superar 200 caracteres.")
    @JsonAlias("nombre")
    private String name;

    @Size(max = 500, message = "La descripción no puede superar 500 caracteres.")
    @JsonAlias("descripcion")
    private String description;

    @NotBlank(message = "El nivel educativo es obligatorio.")
    @Size(max = 30)
    @JsonAlias("nivel")
    private String level;

    @NotNull(message = "Debe seleccionar un curso.")
    @JsonProperty("cursoId")
    @JsonAlias("courseId")
    private Long courseId;
}
