package cl.levelup.backend.service;

import cl.levelup.backend.dto.AuthDtos.*;
import cl.levelup.backend.exception.ConflictoException;
import cl.levelup.backend.model.Rol;
import cl.levelup.backend.model.Usuario;
import cl.levelup.backend.repository.UsuarioRepository;
import cl.levelup.backend.security.JwtService;
import cl.levelup.backend.util.RunUtil;
import cl.levelup.backend.util.Validaciones;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        Usuario u = usuarios.findByCorreoIgnoreCase(req.correo().trim())
                .orElseThrow(() -> new BadCredentialsException("credenciales"));
        if (!encoder.matches(req.password(), u.getPassword())) {
            throw new BadCredentialsException("credenciales");
        }
        return respuesta(u);
    }

    /** El registro público siempre crea usuarios con rol CLIENTE. */
    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        String run = RunUtil.normalizar(req.run());
        Validaciones.validarRun(run);
        Validaciones.validarMayorDeEdad(req.fechaNacimiento());
        String correo = req.correo().trim().toLowerCase();
        if (usuarios.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo");
        }
        if (usuarios.findByRun(run).isPresent()) {
            throw new ConflictoException("Ya existe una cuenta con ese RUN");
        }
        boolean referido = req.codigoReferido() != null && !req.codigoReferido().isBlank();
        Usuario u = usuarios.save(Usuario.builder()
                .run(run)
                .nombre(req.nombre().trim())
                .apellidos(req.apellidos().trim())
                .correo(correo)
                .password(encoder.encode(req.password()))
                .fechaNacimiento(req.fechaNacimiento())
                .rol(Rol.CLIENTE)
                .puntos(referido ? 100 : 0)
                .duoc(Validaciones.esDuoc(correo))
                .region(req.region())
                .comuna(req.comuna())
                .direccion(req.direccion().trim())
                .build());
        return respuesta(u);
    }

    /**
     * Renovación: recibe el token de renovación y entrega un nuevo par de tokens.
     * Se vuelve a leer el usuario en la BD, así el nuevo token refleja su rol actual y un usuario eliminado no puede renovar.
     */
    @Transactional(readOnly = true)
    public AuthResponse renovar(RefreshRequest req) {
        var claims = jwt.validarRefresh(req.refreshToken())
                .orElseThrow(() -> new BadCredentialsException("La sesión expiró, inicia sesión nuevamente"));
        Usuario u = usuarios.findByCorreoIgnoreCase(claims.getSubject())
                .orElseThrow(() -> new BadCredentialsException("La sesión expiró, inicia sesión nuevamente"));
        return respuesta(u);
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(jwt.generarToken(u), jwt.generarRefreshToken(u), UsuarioMapper.toDto(u));
    }
}
