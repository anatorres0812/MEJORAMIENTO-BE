package pe.edu.vallegrande.vgmsgestionacademica.util;

import org.springframework.util.StringUtils;

import java.time.LocalDate;

import pe.edu.vallegrande.vgmsgestionacademica.model.Student;

/**
 * Shared validation rules for person-related fields (documents, phones, dates, email).
 * Centralizes patterns and limits previously duplicated across
 * EstudianteServiceImpl, ProfesorServiceImpl and MatriculaServiceImpl.
 */
public final class PersonValidator {

    private PersonValidator() { }

    // ── Document patterns ──────────────────────────────────────────────
    private static final String DNI_PATTERN      = "\\d{8}";
    private static final String CE_PATTERN       = "\\d{15,20}";
    private static final String PASSPORT_PATTERN = "[A-Za-z0-9]{6,12}";
    private static final int    MIN_DOC_LENGTH   = 6;

    // ── Phone pattern (Peruvian mobile: 9 digits starting with 9) ──────
    private static final String PHONE_PATTERN = "9\\d{8}";

    // ── Maximum age in years for birth date validation ─────────────────
    private static final int MAX_AGE_YEARS = 100;

    // ── Email pattern ──────────────────────────────────────────────────
    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$";

    /**
     * Validates a document number according to its type.
     * DNI → 8 digits, CE → 15-20 digits, PASAPORTE → 6-12 alphanumeric, other → min 6 chars.
     */
    public static void validateDocument(String type, String number) {
        if (!StringUtils.hasText(number))
            throw new IllegalArgumentException("El número de documento es obligatorio.");
        String trimmed = number.trim();
        if ("DNI".equalsIgnoreCase(type))            validateDni(trimmed);
        else if ("CE".equalsIgnoreCase(type))        validateCe(trimmed);
        else if ("PASAPORTE".equalsIgnoreCase(type)) validatePassport(trimmed);
        else                                        validateOther(trimmed);
    }

    private static void validateDni(String trimmed) {
        if (!trimmed.matches(DNI_PATTERN))
            throw new IllegalArgumentException(
                    "El DNI debe tener exactamente 8 dígitos numéricos.");
    }

    private static void validateCe(String trimmed) {
        if (!trimmed.matches(CE_PATTERN))
            throw new IllegalArgumentException(
                    "El Carnet de Extranjería debe tener entre 15 y 20 dígitos numéricos.");
    }

    private static void validatePassport(String trimmed) {
        if (!trimmed.matches(PASSPORT_PATTERN))
            throw new IllegalArgumentException(
                    "El pasaporte debe tener entre 6 y 12 caracteres alfanuméricos.");
    }

    private static void validateOther(String trimmed) {
        if (trimmed.length() < MIN_DOC_LENGTH)
            throw new IllegalArgumentException(
                    "El documento debe tener al menos " + MIN_DOC_LENGTH + " caracteres.");
    }

    /**
     * Validates a Peruvian mobile phone number (optional field).
     * Must be exactly 9 digits starting with 9.
     */
    public static void validatePhone(String phone) {
        if (!StringUtils.hasText(phone)) return;
        String trimmed = phone.trim().replaceAll("\\s", "");
        if (!trimmed.matches(PHONE_PATTERN))
            throw new IllegalArgumentException(
                    "El teléfono debe tener 9 dígitos y comenzar con 9 (ej: 987654321).");
    }

    /**
     * Validates a birth date: cannot be in the future or more than 100 years in the past.
     */
    public static void validateBirthDate(LocalDate date) {
        if (date == null) return;
        LocalDate today = LocalDate.now();
        if (date.isAfter(today))
            throw new IllegalArgumentException(
                    "La fecha de nacimiento no puede ser una fecha futura.");
        if (date.isBefore(today.minusYears(MAX_AGE_YEARS)))
            throw new IllegalArgumentException(
                    "La fecha de nacimiento no puede ser mayor a " + MAX_AGE_YEARS + " años atrás.");
    }

    /**
     * Validates an email address format.
     */
    public static void validateEmail(String email) {
        if (!StringUtils.hasText(email))
            throw new IllegalArgumentException("El correo electrónico es obligatorio.");
        if (!email.matches(EMAIL_PATTERN))
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido.");
    }

    /**
     * Validates all required fields of a Student entity.
     * Centralises the rules shared by StudentServiceImpl and StudentFileServiceImpl
     * so both callers stay in sync when the rules change.
     */
    public static void validateStudentFields(Student student) {
        if (!StringUtils.hasText(student.getStudentCode()))
            throw new IllegalArgumentException("El código del estudiante es obligatorio.");
        if (!StringUtils.hasText(student.getFirstName()))
            throw new IllegalArgumentException("Los nombres del estudiante son obligatorios.");
        if (!StringUtils.hasText(student.getLastName()))
            throw new IllegalArgumentException("Los apellidos del estudiante son obligatorios.");
        validateDocument(student.getDocumentType(), student.getDocumentNumber());
        validatePhone(student.getGuardianPhone());
        validateBirthDate(student.getBirthDate());
    }
}
