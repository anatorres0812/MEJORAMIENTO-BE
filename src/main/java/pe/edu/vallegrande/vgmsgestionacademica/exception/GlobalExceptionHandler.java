
package pe.edu.vallegrande.vgmsgestionacademica.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidArgument(
            IllegalArgumentException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    @ExceptionHandler(DuplicateRecordException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateRecord(
            DuplicateRecordException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleUnauthorized(
            InvalidCredentialsException ex) {

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                ex.getMessage()
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(
            IllegalStateException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            ResourceNotFoundException ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }

    @ExceptionHandler(FileProcessingException.class)
    public ResponseEntity<Map<String, Object>> handleFileProcessing(
            FileProcessingException ex) {

        return buildResponse(
                HttpStatus.UNPROCESSABLE_ENTITY,
                ex.getMessage()
        );
    }

    /**
     * Maneja errores de integridad de SQL Server.
     * No todos los errores de integridad significan duplicidad.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrity(
            DataIntegrityViolationException ex) {

        String detail = getRootMessage(ex);

        log.error("Error de integridad en base de datos: {}", detail, ex);

        String normalized = detail.toLowerCase();

        // Código duplicado: restricción UNIQUE de code.
        if (normalized.contains("uq_course_code")
                || normalized.contains("uk_course_code")) {

            return buildResponse(
                    HttpStatus.CONFLICT,
                    "Ya existe un curso registrado con ese código."
            );
        }

        // Documento duplicado.
        if (normalized.contains("document_number")) {
            return buildResponse(
                    HttpStatus.CONFLICT,
                    "Ya existe un registro con ese número de documento."
            );
        }

        // Correo duplicado.
        if (normalized.contains("email")) {
            return buildResponse(
                    HttpStatus.CONFLICT,
                    "Ya existe un registro con ese correo electrónico."
            );
        }

        // Otros errores de integridad: no afirmar que es duplicado.
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "No se pudo guardar el registro. Verifica los datos y las relaciones asociadas."
        );
    }

    /**
     * Captura errores inesperados y registra el detalle en consola.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(
            Exception ex) {

        log.error("Error inesperado procesando la solicitud", ex);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor. Contacta al administrador."
        );
    }

    private String getRootMessage(Throwable ex) {

        Throwable root = ex;

        while (root.getCause() != null
                && root.getCause() != root) {
            root = root.getCause();
        }

        if (root instanceof SQLException sqlException) {
            return sqlException.getMessage() != null
                    ? sqlException.getMessage()
                    : "";
        }

        return root.getMessage() != null
                ? root.getMessage()
                : "";
    }

    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String message) {

        Map<String, Object> body = new LinkedHashMap<>();

        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);

        return ResponseEntity
                .status(status)
                .body(body);
    }
}
