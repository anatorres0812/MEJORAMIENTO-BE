package pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Summary DTO returned after a bulk enrollment import.
 * Separates accepted and rejected rows so the caller can display
 * per-row errors without re-sending the entire file.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollmentImportResultDto {

    private int totalRead;
    private int imported;
    private int rejected;
    private List<String> errors;
}
