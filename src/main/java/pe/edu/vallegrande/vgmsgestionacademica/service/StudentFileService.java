
package pe.edu.vallegrande.vgmsgestionacademica.service;

import org.springframework.web.multipart.MultipartFile;

import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentImportResultDto;

/**
 * Service contract for student file operations.
 *
 * <p>Defines the operations required to import students from files,
 * generate import templates, and export student information.</p>
 *
 * <p>This interface separates file processing responsibilities
 * from student CRUD operations.</p>
 */
public interface StudentFileService {

    /**
     * Imports student records from an Excel or CSV file.
     *
     * @param file Excel or CSV file uploaded by the user
     * @return summary containing the number of processed,
     *         imported, and rejected records, including errors
     */
    StudentImportResultDto importFile(MultipartFile file);

    /**
     * Generates an Excel template containing the required
     * student import columns and an example record.
     *
     * @return generated Excel file as a byte array
     */
    byte[] generateImportTemplate();

    /**
     * Exports all students that have not been deleted
     * to an Excel workbook.
     *
     * @return generated Excel document as a byte array
     */
    byte[] exportExcel();

    /**
     * Exports all students that have not been deleted
     * to a PDF document.
     *
     * @return generated PDF document as a byte array
     */
    byte[] exportPdf();
}
