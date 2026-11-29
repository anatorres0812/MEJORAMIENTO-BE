
package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentImportResultDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.enrollment.EnrollmentRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;
import pe.edu.vallegrande.vgmsgestionacademica.service.EnrollmentFileService;
import pe.edu.vallegrande.vgmsgestionacademica.service.EnrollmentService;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/matriculas")
@RequiredArgsConstructor
@Tag(
        name = "Matrículas",
        description = "Gestión completa de matrículas con datos del estudiante y apoderado"
)
public class EnrollmentRest {

    private static final MediaType EXCEL_MEDIA_TYPE =
            MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            );

    private final EnrollmentService     service;
    private final EnrollmentFileService fileService;

    @GetMapping
    @Operation(summary = "Listar matrículas por periodo, estudiante o año")
    public ResponseEntity<List<EnrollmentDto>> list(
            @RequestParam(name = "periodoId", required = false) Long periodId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(name = "anio", required = false) Integer year) {

        if (periodId != null) {
            return ResponseEntity.ok(service.findByPeriod(periodId));
        }

        if (studentId != null) {
            return ResponseEntity.ok(service.findByStudent(studentId));
        }

        if (year != null) {
            return ResponseEntity.ok(service.findByYear(year));
        }

        return ResponseEntity.ok(service.findAllActive());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar matrícula por ID")
    public ResponseEntity<EnrollmentDto> findById(
            @PathVariable Long id) {

        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Matrícula no encontrada con id: " + id
                        )
                );
    }

    @PostMapping
    @Operation(summary = "Registrar matrícula")
    public ResponseEntity<EnrollmentDto> create(
            @Valid @RequestBody EnrollmentRequestDto request) {

        EnrollmentDto created = service.save(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar matrícula")
    public ResponseEntity<EnrollmentDto> update(
            @PathVariable Long id,
            @Valid @RequestBody EnrollmentRequestDto request) {

        return service.update(id, request)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Matrícula no encontrada con id: " + id
                        )
                );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar matrícula lógicamente")
    public ResponseEntity<EnrollmentDto> delete(
            @PathVariable Long id) {

        return service.delete(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Matrícula no encontrada con id: " + id
                        )
                );
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restaurar matrícula eliminada")
    public ResponseEntity<EnrollmentDto> restore(
            @PathVariable Long id) {

        return service.restore(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Matrícula no encontrada con id: " + id
                        )
                );
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Listar matrículas eliminadas")
    public ResponseEntity<List<EnrollmentDto>> findAllDeleted() {
        return ResponseEntity.ok(service.findAllDeleted());
    }

    @GetMapping(
            value = "/plantilla",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    )
    @Operation(summary = "Descargar plantilla Excel para matrículas")
    @ApiResponse(
            responseCode = "200",
            description = "Plantilla Excel generada",
            content = @Content(
                    mediaType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            )
    )
    public ResponseEntity<byte[]> downloadTemplate() {

        byte[] file = fileService.generateImportTemplate();

        return excelResponse(file, "Plantilla_Matriculas.xlsx");
    }

    @PostMapping(
            value = "/importar",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(
            summary = "Importar matrículas desde Excel o CSV",
            description = "Importa archivos con 13 columnas: studentId, educationLevel, " +
                    "gradeId, sectionId, periodId, academicYear, enrollmentDate, status, " +
                    "guardianDni, guardianFirstName, guardianLastName, " +
                    "guardianRelationship y guardianPhone."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Importación procesada"
    )
    public ResponseEntity<EnrollmentImportResultDto> importFile(
            @Parameter(
                    description = "Archivo Excel (.xlsx) o CSV (.csv)",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                            schema = @Schema(type = "string", format = "binary")
                    )
            )
            @RequestParam("file") MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un archivo para importar."
            );
        }

        return ResponseEntity.ok(fileService.importFile(file));
    }

    @GetMapping(
            value = "/exportar/excel",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    )
    @Operation(
            summary = "Exportar matrículas a Excel",
            description = "Descarga un reporte Excel de las matrículas no eliminadas."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Archivo Excel generado correctamente",
            content = @Content(
                    mediaType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            )
    )
    public ResponseEntity<byte[]> exportExcel() {

        byte[] file = fileService.exportExcel();

        return excelResponse(file, "Reporte_Matriculas.xlsx");
    }

    @GetMapping(
            value = "/exportar/pdf",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    @Operation(
            summary = "Exportar matrículas a PDF",
            description = "Descarga un reporte PDF de las matrículas no eliminadas."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Archivo PDF generado correctamente",
            content = @Content(mediaType = "application/pdf")
    )
    public ResponseEntity<byte[]> exportPdf() {

        byte[] file = fileService.exportPdf();

        return pdfResponse(file, "Reporte_Matriculas.pdf");
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] file, String filename) {

        if (file == null || file.length == 0) {
            throw new IllegalStateException(
                    "No se pudo generar el PDF de matrículas."
            );
        }

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_PDF);

        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(filename, StandardCharsets.UTF_8)
                        .build()
        );

        headers.setContentLength(file.length);
        headers.setCacheControl("no-cache, no-store, must-revalidate");

        return new ResponseEntity<>(file, headers, HttpStatus.OK);
    }

    private ResponseEntity<byte[]> excelResponse(
            byte[] file,
            String filename) {

        if (file == null || file.length == 0) {
            throw new IllegalStateException(
                    "No se pudo generar el archivo Excel: " + filename
            );
        }

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(EXCEL_MEDIA_TYPE);

        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(filename, StandardCharsets.UTF_8)
                        .build()
        );

        headers.setContentLength(file.length);
        headers.setCacheControl("no-cache, no-store, must-revalidate");

        return new ResponseEntity<>(
                file,
                headers,
                HttpStatus.OK
        );
    }
}
