package pe.edu.vallegrande.vgmsgestionacademica.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentRequestDto;
import pe.edu.vallegrande.vgmsgestionacademica.dto.student.StudentImportResultDto;
import pe.edu.vallegrande.vgmsgestionacademica.service.StudentService;
import pe.edu.vallegrande.vgmsgestionacademica.exception.ResourceNotFoundException;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/estudiantes")
@RequiredArgsConstructor
@Tag(name = "Estudiantes", description = "Gestión de estudiantes")
public class StudentRest {

    private static final MediaType EXCEL_MEDIA_TYPE =
            MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final StudentService studentService;

    @GetMapping
    @Operation(summary = "Listar todos los estudiantes sin eliminados")
    public ResponseEntity<List<StudentDto>> findAll() {
        return ResponseEntity.ok(studentService.findAll());
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar estudiantes activos")
    public ResponseEntity<List<StudentDto>> findAllActive() {
        return ResponseEntity.ok(studentService.findAllActive());
    }

    @GetMapping("/inactivos")
    @Operation(summary = "Listar estudiantes inactivos")
    public ResponseEntity<List<StudentDto>> findAllInactive() {
        return ResponseEntity.ok(studentService.findAllInactive());
    }

    @GetMapping("/eliminados")
    @Operation(summary = "Listar estudiantes eliminados")
    public ResponseEntity<List<StudentDto>> findAllDeleted() {
        return ResponseEntity.ok(studentService.findAllDeleted());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar estudiante por ID")
    public ResponseEntity<StudentDto> findById(@PathVariable Long id) {
        return studentService.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Estudiante no encontrado con id: " + id));
    }

    @PostMapping
    @Operation(summary = "Registrar un estudiante")
    public ResponseEntity<StudentDto> create(
            @Valid @RequestBody StudentRequestDto request) {

        System.out.println("========== DEBUG STUDENT CONTROLLER ==========");
        System.out.println("Código recibido: [" + request.getStudentCode() + "]");
        System.out.println("Documento: [" + request.getDocumentNumber() + "]");
        System.out.println("Nombre: [" + request.getFirstName() + "]");
        System.out.println("==============================================");

        StudentDto created = studentService.save(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar estudiante")
    public ResponseEntity<StudentDto> update(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequestDto request) {

        return studentService.update(id, request)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Estudiante no encontrado con id: " + id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar estudiante lógicamente")
    public ResponseEntity<StudentDto> delete(@PathVariable Long id) {

        return studentService.delete(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Estudiante no encontrado con id: " + id));
    }

    @PatchMapping({"/{id}/restore", "/{id}/restaurar"})
    @Operation(summary = "Restaurar estudiante eliminado")
    public ResponseEntity<StudentDto> restore(@PathVariable Long id) {

        return studentService.restore(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Estudiante no encontrado con id: " + id));
    }

    @GetMapping(
            value = "/plantilla",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    )
    @Operation(summary = "Descargar plantilla Excel para importar estudiantes")
    @ApiResponse(
            responseCode = "200",
            description = "Plantilla Excel generada correctamente",
            content = @Content(
                    mediaType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            )
    )
    public ResponseEntity<byte[]> downloadTemplate() {
        byte[] file = studentService.generateImportTemplate();
        return excelResponse(file, "Plantilla_Estudiantes.xlsx");
    }

    @PostMapping(
            value = "/importar",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(
            summary = "Importar estudiantes desde Excel o CSV",
            description = "Importa registros desde archivos .xlsx o .csv."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Importación procesada"),
            @ApiResponse(responseCode = "400", description = "Archivo inválido")
    })
    public ResponseEntity<StudentImportResultDto> importFile(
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
                    "Debe seleccionar un archivo para importar.");
        }

        return ResponseEntity.ok(studentService.importFile(file));
    }

    @GetMapping(
            value = "/exportar/excel",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    )
    @Operation(
            summary = "Exportar estudiantes a Excel",
            description = "Descarga el reporte de estudiantes en formato XLSX."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Archivo Excel generado correctamente",
            content = @Content(
                    mediaType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            )
    )
    public ResponseEntity<byte[]> exportExcel() {
        byte[] file = studentService.exportExcel();
        return excelResponse(file, "Reporte_Estudiantes.xlsx");
    }

    @GetMapping(
            value = "/exportar/pdf",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    @Operation(
            summary = "Exportar estudiantes a PDF",
            description = "Descarga el reporte de estudiantes en formato PDF."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Archivo PDF generado correctamente",
            content = @Content(mediaType = "application/pdf")
    )
    public ResponseEntity<byte[]> exportPdf() {

        byte[] file = studentService.exportPdf();

        if (file == null || file.length == 0) {
            throw new IllegalStateException(
                    "No se pudo generar el PDF de estudiantes.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(
                                "Reporte_Estudiantes.pdf",
                                StandardCharsets.UTF_8)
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
                    "No se pudo generar el archivo Excel: " + filename);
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

        return new ResponseEntity<>(file, headers, HttpStatus.OK);
    }
}
