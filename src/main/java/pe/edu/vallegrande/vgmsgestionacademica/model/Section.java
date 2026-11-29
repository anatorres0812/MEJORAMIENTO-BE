package pe.edu.vallegrande.vgmsgestionacademica.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "section", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Section {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "section_id")
    private Long id;

    @Column(name = "section_name", nullable = false, length = 100)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grade_id", nullable = false)
    @JsonIgnoreProperties({"sections"})
    private Grade grade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_period_id")
    private Period academicPeriod;

    @Column(name = "classroom_id")
    private Long classroomId;

    @Column(name = "shift", nullable = false, length = 10)
    private String shift;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "status", nullable = false, length = 15)
    private String status;

    @Transient
    public Long getGradeId() {
        return grade != null ? grade.getId() : null;
    }

    @Transient
    public String getGradeName() {
        return grade != null ? grade.getName() : null;
    }

    @Transient
    public String getLevel() {
        return grade != null ? grade.getLevel() : null;
    }

    @Transient
    public Long getPeriodId() {
        return academicPeriod != null ? academicPeriod.getId() : null;
    }

    @Transient
    public String getPeriodName() {
        return academicPeriod != null ? academicPeriod.getName() : null;
    }
}