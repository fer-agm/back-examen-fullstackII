package cl.levelup.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import cl.levelup.backend.exception.ErrorResponse;
import cl.levelup.backend.repository.UsuarioRepository;
import cl.levelup.backend.security.JwtAuthenticationFilter;
import cl.levelup.backend.security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String API = "/api/v1";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService, UsuarioRepository usuarios,
                                           ObjectMapper mapper) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)           // API stateless con JWT: no hay cookies de sesión
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) -> escribir(res, mapper, 401, "Unauthorized", "Debes iniciar sesión para acceder a este recurso", req.getRequestURI()))
                .accessDeniedHandler((req, res, ex) -> escribir(res, mapper, 403, "Forbidden", "No tienes permisos para realizar esta acción", req.getRequestURI())))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // Swagger
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // Autenticación
                .requestMatchers(HttpMethod.POST, API + "/auth/login", API + "/auth/register", API + "/auth/refresh").permitAll()
                .requestMatchers(API + "/auth/me").authenticated()
                // Catálogo: lectura pública (tienda), escritura solo ADMIN
                .requestMatchers(HttpMethod.GET, API + "/productos/criticos").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, API + "/productos", API + "/productos/**", API + "/categorias", API + "/categorias/**").permitAll()
                .requestMatchers(API + "/productos/**", API + "/categorias/**").hasRole("ADMIN")
                // Perfil propio
                .requestMatchers(API + "/usuarios/me").authenticated()
                // Gestión de usuarios: solo ADMIN
                .requestMatchers(API + "/usuarios/**").hasRole("ADMIN")
                // Boletas (órdenes)
                .requestMatchers(HttpMethod.POST, API + "/boletas/checkout").authenticated()
                .requestMatchers(HttpMethod.GET, API + "/boletas/mias").authenticated()
                .requestMatchers(HttpMethod.GET, API + "/boletas").hasAnyRole("ADMIN", "VENDEDOR")
                .requestMatchers(HttpMethod.GET, API + "/boletas/**").authenticated() // el servicio valida que sea dueño o staff
                .anyRequest().denyAll())
            .addFilterBefore(new JwtAuthenticationFilter(jwtService, usuarios), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins}") String origins) {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::trim).toList());
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }

    private void escribir(HttpServletResponse res, ObjectMapper mapper, int status, String error, String msg, String ruta) throws IOException {
        res.setStatus(status);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        mapper.writeValue(res.getWriter(), new ErrorResponse(LocalDateTime.now().toString(), status, error, msg, ruta, null));
    }
}
