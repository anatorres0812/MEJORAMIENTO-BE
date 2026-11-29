package pe.edu.vallegrande.vgmsgestionacademica.exception;

/**
 * Thrown when login credentials are invalid or the account is inactive.
 * Mapped to HTTP 401 Unauthorized by {@link GlobalExceptionHandler}.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
