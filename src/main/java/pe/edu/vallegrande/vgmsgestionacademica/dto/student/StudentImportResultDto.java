package pe.edu.vallegrande.vgmsgestionacademica.dto.student;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Summary DTO returned after a bulk student import.
 * Separates accepted and rejected rows so the caller can display
 * per-row errors without re-sending the entire file.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentImportResultDto {

    /** Total rows read from the file, excluding the header row. */
    private int totalRead;

    /** Rows successfully persisted. */
    private int imported;

    /** Rows rejected due to duplicates or invalid data. */
    private int rejected;

    /** One error message per rejected row, in file order. */
    private List<String> errors;
}
