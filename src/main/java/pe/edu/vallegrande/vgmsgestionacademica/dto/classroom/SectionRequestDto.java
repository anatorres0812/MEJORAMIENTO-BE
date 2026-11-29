package pe.edu.vallegrande.vgmsgestionacademica.dto.classroom;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SectionRequestDto {

    @NotBlank(message = "El nombre de la sección es obligatorio.")
    @Size(max = 50, message = "El nombre no puede superar 50 caracteres.")
    private String name;

    @NotNull(message = "El identificador del grado es obligatorio.")
    @JsonProperty("gradoId")
    private Long gradeId;

    @Positive(message = "La capacidad debe ser un número positivo.")
    private Integer capacity;

    @Size(max = 10, message = "El turno no puede superar 10 caracteres.")
    private String shift;

    private String status;
}
