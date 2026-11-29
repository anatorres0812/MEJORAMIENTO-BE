package pe.edu.vallegrande.vgmsgestionacademica.exception;

/**
 * Thrown when reading or generating a file (Excel, CSV, PDF) fails.
 * Mapped to HTTP 422 Unprocessable Entity by {@link GlobalExceptionHandler}
 * so callers can distinguish a file-format problem from a generic 500.
 */
public class FileProcessingException extends RuntimeException {

    public FileProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
