package pe.edu.vallegrande.vgmsgestionacademica.exception;

/**
 * Thrown when a requested resource does not exist in the database.
 * Mapped to HTTP 404 Not Found by {@link GlobalExceptionHandler}.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
