package pe.edu.vallegrande.vgmsgestionacademica.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * HTTP security configuration.
 *
 * <p>All endpoints are intentionally left open at the Spring Security layer
 * ({@code permitAll}) because this microservice relies on application-level
 * authentication: callers obtain a session token from {@code POST /api/usuarios/login}
 * and pass it in the {@code Authorization: Bearer <token>} header; {@link
 * pe.edu.vallegrande.vgmsgestionacademica.util.AuditHelper} reads that header to
 * record the acting user in the audit log.</p>
 *
 * <p><strong>Consequence:</strong> without a Spring Security filter validating
 * tokens, any request that omits the header is still accepted by the HTTP layer.
 * Callers can pass any value and the audit log will record whatever they send.
 * This is acceptable for the current academic deployment where all consumers are
 * trusted internal services; if the system is ever exposed to untrusted clients
 * a proper JWT filter must be added before this {@code permitAll} rule.</p>
 *
 * <p>CSRF is disabled because the API is stateless (no cookies, no browser sessions).
 * Session creation is set to {@code STATELESS} for the same reason.</p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
