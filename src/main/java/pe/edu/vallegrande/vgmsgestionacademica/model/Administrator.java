package pe.edu.vallegrande.vgmsgestionacademica.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "administrator", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
/**
 * System administrator account stored in the {@code administrator} table.
 * Administrators authenticate via email and password; there is no soft-delete â€”
 * accounts are managed directly in the database.
 */public class Administrator {

    private static final int NAME_MAX_LENGTH     = 100;
    private static final int EMAIL_MAX_LENGTH    = 100;
    private static final int PASSWORD_MAX_LENGTH = 255;
    private static final int ROLE_MAX_LENGTH     = 20;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nombre", nullable = false, length = NAME_MAX_LENGTH)
    private String name;

    @Column(name = "correo", nullable = false, unique = true, length = EMAIL_MAX_LENGTH)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password", nullable = false, length = PASSWORD_MAX_LENGTH)
    private String password;

    @Column(name = "rol", nullable = false, length = ROLE_MAX_LENGTH)
    private String role;
}
