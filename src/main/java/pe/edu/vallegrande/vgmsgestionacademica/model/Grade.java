
package pe.edu.vallegrande.vgmsgestionacademica.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "grade_level", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/**
 * A school grade (year) within an education level.
 */
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "grade_id")
    private Long id;

    @Column(name = "grade_name", nullable = false, length = 100)
    private String name;

    @Column(name = "education_level", nullable = false, length = 30)
    private String level;

    @Column(name = "grade_order")
    private Integer sortOrder;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "status", length = 10)
    private String status;

    // Estos campos no existen en dbo.grade_level.
    // Se conservan en Java, pero no se persisten en SQL Server.

    @Transient
    private LocalDateTime createdAt;

    @Transient
    private LocalDateTime updatedAt;

    @Transient
    private LocalDateTime deletedAt;

    @Transient
    private LocalDateTime restoredAt;
}
