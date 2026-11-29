
package pe.edu.vallegrande.vgmsgestionacademica.dto.course;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.vallegrande.vgmsgestionacademica.model.Course;

import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseDto {

    private Long id;
    private String code;
    private String name;
    private String description;
    private String level;
    private Integer weeklyHours;

    @JsonProperty("profesorId")
    private Long teacherId;

    private String teacherName;

    @JsonProperty("gradoIds")
    private List<Long> gradeIds;

    private List<String> gradeNames;
    private String status;

    public static CourseDto from(Course course) {
        if (course == null) {
            return null;
        }

        return CourseDto.builder()
                .id(course.getId())
                .code(course.getCode())
                .name(course.getName())
                .description(course.getDescription())
                .level(course.getLevel())
                .weeklyHours(course.getWeeklyHours())
                .teacherId(
                        course.getTeacher() != null
                                ? course.getTeacher().getId()
                                : null
                )
                .teacherName(
                        course.getTeacher() != null
                                ? course.getTeacher().getFirstName()
                                    + " " + course.getTeacher().getLastName()
                                : null
                )
                .gradeIds(
                        course.getGrades() != null
                                ? course.getGrades().stream()
                                    .map(grade -> grade.getId())
                                    .collect(Collectors.toList())
                                : List.of()
                )
                .gradeNames(
                        course.getGrades() != null
                                ? course.getGrades().stream()
                                    .map(grade -> grade.getName())
                                    .collect(Collectors.toList())
                                : List.of()
                )
                .status(course.getStatus())
                .build();
    }
}
