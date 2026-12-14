package cl.levelup.backend.controller;

import cl.levelup.backend.dto.AuthDtos.*;
import cl.levelup.backend.dto.UsuarioDto;
import cl.levelup.backend.service.AuthService;
import cl.levelup.backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Login, registro y usuario actual (JWT)")
public class AuthController {

    private final AuthService auth;
    private final UsuarioService usuarios;

    public AuthController(AuthService auth, UsuarioService usuarios) {
        this.auth = auth;
        this.usuarios = usuarios;
    }

    @Operation(summary = "Iniciar sesión", description = "Devuelve un token JWT y los datos del usuario. 200 OK, 400 datos inválidos, 401 credenciales incorrectas.")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return auth.login(req);
    }

    @Operation(summary = "Registrar cliente", description = "Crea un usuario con rol CLIENTE (mayor de 18 años). 201 creado, 400 datos inválidos, 409 correo repetido.")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegistroRequest req) {
        return auth.registrar(req);
    }

    @Operation(summary = "Renovar sesión", description = "Recibe el token de renovación y devuelve un nuevo token de acceso y de renovación. 200 OK, 401 si el token de renovación es inválido o expiró.")
    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest req) {
        return auth.renovar(req);
    }

    @Operation(summary = "Usuario autenticado", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me")
    public UsuarioDto me(Authentication authentication) {
        return usuarios.obtenerPorCorreo(authentication.getName());
    }
}
