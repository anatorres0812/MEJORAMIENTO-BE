
package pe.edu.vallegrande.vgmsgestionacademica.util;

public final class EntityStatus {

    private EntityStatus() {
    }

    // Estados generales
    public static final String ACTIVE = "ACTIVO";
    public static final String INACTIVE = "INACTIVO";
    public static final String DELETED = "ELIMINADO";

    // Matrículas
    public static final String ENROLLED = "MATRICULADO";
    public static final String PENDING = "PENDIENTE";
    public static final String TRANSFERRED = "TRASLADADO";
    public static final String WITHDRAWN = "RETIRADO";

    // Contactos
    public static final String READ = "LEIDO";

    // Roles
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_ADMIN = "ADMIN";

    // Niveles educativos
    public static final String LEVEL_PRIMARY = "PRIMARIA";

    // Institución
    public static final String INSTITUTION_CODE = "IEP 20973";
}
