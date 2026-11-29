
package pe.edu.vallegrande.vgmsgestionacademica.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "aula",
    schema = "dbo",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_aula_grado_seccion_anio",
            columnNames = {
                "grado_id",
                "seccion_id",
                "academic_year"
            }
        )
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Classroom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "aula_id")
    private Long id;

    @Column(name = "code", nullable = false, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "education_level", nullable = false, length = 15)
    private String educationLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grado_id", nullable = false)
    private Grade grade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seccion_id", nullable = false)
    private Section section;

    @Column(name = "academic_year", nullable = false)
    private Integer academicYear;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profesor_id")
    private Teacher teacher;
}
