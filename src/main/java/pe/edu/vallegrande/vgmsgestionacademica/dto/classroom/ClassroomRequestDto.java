
package pe.edu.vallegrande.vgmsgestionacademica.dto.classroom;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ClassroomRequestDto {

    @JsonAlias({"codigo", "code"})
    private String code;

    @JsonAlias({"nombre", "name"})
    private String name;

    @JsonAlias({"nivelEducativo", "educationLevel"})
    private String educationLevel; // INICIAL | PRIMARIA | SECUNDARIA

    @JsonProperty("gradoId")
    @JsonAlias("gradeId")
    private Long gradeId;

    @JsonProperty("seccionId")
    @JsonAlias("sectionId")
    private Long sectionId;

    @JsonProperty("academicYear")
    @JsonAlias("anioAcademico")
    private Integer academicYear;

    @JsonProperty("capacity")
    @JsonAlias("capacidad")
    private Integer capacity;

    @JsonProperty("profesorId")
    @JsonAlias("teacherId")
    private Long teacherId;

    private String status;
}
