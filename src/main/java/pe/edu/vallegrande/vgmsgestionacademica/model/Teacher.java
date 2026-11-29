
package pe.edu.vallegrande.vgmsgestionacademica.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "teacher", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Teacher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "teacher_id")
    private Long id;

    // Tipo de documento
    @JsonAlias({"tipoDocumento"})
    @Column(name = "document_type", nullable = false, length = 10)
    private String documentType;

    // Número de documento
    @JsonAlias({"numeroDocumento"})
    @Column(name = "document_number", nullable = false, unique = true, length = 20)
    private String documentNumber;

    // Nombres
    @JsonAlias({"nombres"})
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    // Apellidos
    @JsonAlias({"apellidos"})
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    // Especialidad
    @JsonAlias({"especialidad"})
    @Column(name = "specialty", length = 150)
    private String specialty;

    // Nivel educativo
    @JsonAlias({"nivelEducativo"})
    @Column(name = "education_level", length = 100)
    private String level;

    // Teléfono
    @JsonAlias({"telefono"})
    @Column(name = "phone", length = 20)
    private String phone;

    // Correo electrónico
    @JsonAlias({"correo", "correoElectronico"})
    @Column(name = "email", length = 150)
    private String email;

    // Fecha de contratación
    @JsonAlias({"fechaContratacion"})
    @Column(name = "hire_date")
    private LocalDate hireDate;

    // Estado del profesor
    @Column(name = "status", nullable = false, length = 15)
    private String status;

    // Auditoría: columnas existentes en dbo.teacher
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Campos que no existen físicamente en dbo.teacher
    @Transient
    private LocalDateTime deletedAt;

    @Transient
    private LocalDateTime restoredAt;

    // Asignar fechas automáticamente al registrar
    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;

        if (status == null) {
            status = "ACTIVO";
        }
    }

    // Actualizar fecha al modificar
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
