package pe.edu.vallegrande.vgmsgestionacademica.exception;

/**
 * Thrown when a create or import operation attempts to persist a record
 * that conflicts with a unique constraint (e.g. duplicate document number
 * or student code). Maps to HTTP 409 Conflict.
 */
public class DuplicateRecordException extends RuntimeException {

    public DuplicateRecordException(String message) {
        super(message);
    }
}
