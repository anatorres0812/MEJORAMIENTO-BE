package pe.edu.vallegrande.vgmsgestionacademica.service;

import org.springframework.web.multipart.MultipartFile;
import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentImportResultDto;

/**
 * File operations for enrollments: bulk import, template generation and export.
 * Separated from {@link EnrollmentService} so the enrollment lifecycle and
 * the file I/O have independent reasons to change.
 */
public interface EnrollmentFileService {
    EnrollmentImportResultDto importFile(MultipartFile file);
    byte[] generateImportTemplate();
    byte[] exportExcel();
    byte[] exportPdf();
}
