package pe.edu.vallegrande.vgmsgestionacademica.service;

import org.springframework.web.multipart.MultipartFile;
import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentImportResultDto;
import pe.edu.vallegrande.vgmsgestionacademica.model.Student;

import java.util.List;
import java.util.Optional;

/**
 * Student lifecycle and bulk-import operations.
 * Manages both the entity-level operations (used internally) and the DTO-based
 * operations exposed by the REST layer. File import and export are delegated to
 * {@link pe.edu.vallegrande.vgmsgestionacademica.service.StudentFileService}.
 */
public interface StudentService {

    List<Student> list();
    Student findEntityById(Long id);
    Student update(Long id, Student updatedStudent);

    List<StudentDto> findAll();
    List<StudentDto> findAllActive();
    List<StudentDto> findAllInactive();
    List<StudentDto> findAllDeleted();
    Optional<StudentDto> findById(Long id);
    StudentDto save(StudentRequestDto request);
    Optional<StudentDto> update(Long id, StudentRequestDto request);
    Optional<StudentDto> delete(Long id);
    Optional<StudentDto> restore(Long id);

    // ── Importación ──────────────────────────────────────────────────────

    /**
     * Importa estudiantes desde un archivo Excel (.xlsx) o CSV (.csv).
     * Detecta el formato por extensión del nombre de archivo.
     *
     * @param file archivo multipart enviado en el request
     * @return resumen con totales y errores
     */
    StudentImportResultDto importFile(MultipartFile file);

    /** Genera un Excel vacío con las cabeceras exactas para importación. */
    byte[] generateImportTemplate();

    // ── Exportación ──────────────────────────────────────────────────────

    /**
     * Genera un archivo Excel (.xlsx) con todos los estudiantes no eliminados.
     *
     * @return bytes del archivo Excel
     */
    byte[] exportExcel();

    /**
     * Genera un documento PDF con todos los estudiantes no eliminados.
     *
     * @return bytes del PDF
     */
    byte[] exportPdf();
}
