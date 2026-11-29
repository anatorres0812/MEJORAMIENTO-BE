package pe.edu.vallegrande.vgmsgestionacademica.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "grade_record", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/**
 * A score awarded to a student for one {@link Competency} within one
 * {@link Enrollment} during one {@link Period}. The combination of
 * enrollment+competency+period is unique.
 */public class Score extends AuditBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "grade_record_id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "enrollment_id", nullable = false)
    private Enrollment enrollment;

    @ManyToOne
    @JoinColumn(name = "competency_id", nullable = false)
    private Competency competency;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne
    @JoinColumn(name = "academic_period_id", nullable = false)
    private Period period;

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private Teacher teacher;

    @Column(name = "score", nullable = false, length = 5)
    private String score; // '15', 'A', 'AD', etc.

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "registration_date")
    private String registrationDate;

    @Column(name = "status", length = 10)
    private String status; // ACTIVO | ELIMINADO
}
