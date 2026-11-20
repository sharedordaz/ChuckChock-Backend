package chuckchock_backend.security;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/ws/**").permitAll()
                        .requestMatchers("/token-demo").permitAll()
                        .requestMatchers("/api/admin/**").hasAnyRole("ADMIN_SOPORTE", "ADMIN_FINANZAS", "ADMIN_SUPERADMIN")
                        .requestMatchers("/api/conductor/**").hasRole("CONDUCTOR")
                        .requestMatchers("/api/pasajero/**").hasRole("PASAJERO")
                        .requestMatchers("/api/viajes/**").authenticated()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) ->
                                writeApiError(response, request.getRequestURI(),
                                        HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized", "No autenticado"))
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                writeApiError(response, request.getRequestURI(),
                                        HttpServletResponse.SC_FORBIDDEN, "Forbidden", "No tienes permisos para realizar esta acción")));

        return http.build();
    }

    private void writeApiError(HttpServletResponse response, String path, int status,
                               String error, String mensaje) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json");

        String json = "{\"timestamp\":\"" + OffsetDateTime.now()
                + "\",\"status\":" + status
                + ",\"error\":\"" + jsonEscape(error)
                + "\",\"mensaje\":\"" + jsonEscape(mensaje)
                + "\",\"path\":\"" + jsonEscape(path) + "\"}";
        response.getWriter().write(json);
    }

    private String jsonEscape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
