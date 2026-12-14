package cl.levelup.backend.security;

import cl.levelup.backend.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

/**
 * Genera y valida los tokens JWT (HS256).
 * - Token de acceso ("access"): vida corta, se envía en cada petición.
 * - Token de renovación ("refresh"): vida larga, solo sirve en POST /auth/refresh para obtener un nuevo par de tokens.
 * El claim "typ" impide usar un token de renovación como token de acceso (y viceversa).
 */
@Service
public class JwtService {

    private static final String ACCESS = "access";
    private static final String REFRESH = "refresh";

    private final SecretKey key;
    private final long expirationMs;
    private final long refreshExpirationMs;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-ms}") long expirationMs,
                      @Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generarToken(Usuario u) {
        return construir(u, expirationMs, ACCESS);
    }

    public String generarRefreshToken(Usuario u) {
        return construir(u, refreshExpirationMs, REFRESH);
    }

    private String construir(Usuario u, long duracionMs, String tipo) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(u.getCorreo())
                .claim("rol", u.getRol().name())
                .claim("typ", tipo)
                .issuedAt(new Date(now))
                .expiration(new Date(now + duracionMs))
                .signWith(key)
                .compact();
    }

    /** Claims si es un token de acceso válido y vigente. */
    public Optional<Claims> validarAcceso(String token) {
        return validar(token, ACCESS);
    }

    /** Claims si es un token de renovación válido y vigente. */
    public Optional<Claims> validarRefresh(String token) {
        return validar(token, REFRESH);
    }

    private Optional<Claims> validar(String token, String tipo) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            return tipo.equals(claims.get("typ", String.class)) ? Optional.of(claims) : Optional.empty();
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
