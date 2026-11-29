package pe.edu.vallegrande.vgmsgestionacademica.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC configuration.
 * Only responsible for CORS policy.
 * OpenAPI metadata lives in {@link OpenApiConfig}.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private static final String CORS_PATH_PATTERN  = "/**";
    private static final String CORS_ORIGIN_PATTERN = "*";
    private static final String[] CORS_ALLOWED_METHODS = {
            "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
    };

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping(CORS_PATH_PATTERN)
                .allowedOriginPatterns(CORS_ORIGIN_PATTERN)
                .allowedMethods(CORS_ALLOWED_METHODS)
                .allowedHeaders(CORS_ORIGIN_PATTERN)
                .allowCredentials(false);
    }
}
