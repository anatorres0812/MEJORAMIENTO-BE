
package pe.edu.vallegrande.vgmsgestionacademica.model;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class StudentGuardianId implements Serializable {

    private Long student;
    private Long guardian;
}
