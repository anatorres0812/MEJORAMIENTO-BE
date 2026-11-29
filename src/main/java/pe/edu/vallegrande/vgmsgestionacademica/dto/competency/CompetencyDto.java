
package pe.edu.vallegrande.vgmsgestionacademica.dto.competency;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.vallegrande.vgmsgestionacademica.model.Competency;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetencyDto {

    private Long id;
    private String code;
    private String name;
    private String description;

    @JsonProperty("cursoId")
    private Long courseId;

    @JsonProperty("cursoNombre")
    private String courseName;

    private String level;
    private String status;

    @JsonProperty("gradoIds")
    private List<Long> gradeIds;

    @JsonProperty("gradoNombres")
    private List<String> gradeNames;

    public static CompetencyDto from(Competency competency) {

        if (competency == null) {
            return null;
        }

        List<Long> ids = competency.getCourse() != null
                && competency.getCourse().getGrades() != null
                ? competency.getCourse().getGrades()
                    .stream()
                    .map(grade -> grade.getId())
                    .toList()
                : List.of();

        List<String> names = competency.getCourse() != null
                && competency.getCourse().getGrades() != null
                ? competency.getCourse().getGrades()
                    .stream()
                    .map(grade -> grade.getName())
                    .toList()
                : List.of();

        return CompetencyDto.builder()
                .id(competency.getId())
                .code(competency.getCode())
                .name(competency.getName())
                .description(competency.getDescription())
                .courseId(
                        competency.getCourse() != null
                                ? competency.getCourse().getId()
                                : null
                )
                .courseName(
                        competency.getCourse() != null
                                ? competency.getCourse().getName()
                                : null
                )
                .level(competency.getLevel())
                .status(competency.getStatus())
                .gradeIds(ids)
                .gradeNames(names)
                .build();
    }
}
