package pe.edu.vallegrande.vgmsgestionacademica.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Utility class shared by service implementations to extract the current
 * user from the HTTP request and to serialize objects to JSON for the
 * audit log.
 */
public final class AuditHelper {

    private static final Logger log = LoggerFactory.getLogger(AuditHelper.class);

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    // The "Bearer " prefix is 7 characters; extracting to a constant prevents
    // a silent bug if the prefix ever changes (e.g. to "Token ").
    private static final int BEARER_PREFIX_LENGTH = 7;

    private AuditHelper() {}

    /**
     * Resolves the currently authenticated username from the Authorization header.
     * Falls back to "system" if the header is absent or cannot be decoded.
     */
    public static String currentUser() {
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                String auth = attrs.getRequest().getHeader("Authorization");
                if (auth != null && auth.startsWith("Bearer ")) {
                    String encoded = auth.substring(BEARER_PREFIX_LENGTH);
                    String decoded = new String(java.util.Base64.getDecoder().decode(encoded));
                    return decoded.split(":")[0];
                }
            }
        } catch (ClassCastException | IllegalArgumentException ex) {
            log.warn("AuditHelper.currentUser: could not resolve user from request context", ex);
        }
        return "system";
    }

    /**
     * Returns the IP address of the current request, or null if unavailable.
     */
    public static String currentIp() {
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                String ip = attrs.getRequest().getHeader("X-Forwarded-For");
                if (ip != null && !ip.isBlank()) return ip.split(",")[0].trim();
                return attrs.getRequest().getRemoteAddr();
            }
        } catch (ClassCastException ex) {
            log.warn("AuditHelper.currentIp: could not resolve IP from request context", ex);
        }
        return null;
    }

    /**
     * Serializes any object to a JSON string for storage in audit_log.
     * Returns null if the object is null. If serialization fails, logs a warning
     * and falls back to {@code toString()} so the audit record is never lost.
     */
    public static String toJson(Object value) {
        if (value == null) return null;
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            log.warn("AuditHelper.toJson: JSON serialization failed for {}, falling back to toString()",
                    value.getClass().getSimpleName(), ex);
            return value.toString();
        }
    }
}
