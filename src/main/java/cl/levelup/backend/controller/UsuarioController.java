package cl.levelup.backend.controller;

import cl.levelup.backend.dto.PerfilRequest;
import cl.levelup.backend.dto.UsuarioDto;
import cl.levelup.backend.dto.UsuarioRequest;
import cl.levelup.backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Gestión de usuarios (solo ADMIN) y perfil propio")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @Operation(summary = "Actualizar mi perfil (cualquier usuario autenticado)", description = "Permite cambiar datos personales, dirección y contraseña")
    @PutMapping("/me")
    public UsuarioDto actualizarPerfil(Authentication auth, @Valid @RequestBody PerfilRequest req) {
        return service.actualizarPerfil(auth.getName(), req);
    }

    @Operation(summary = "Listar usuarios (ADMIN)")
    @GetMapping
    public List<UsuarioDto> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener usuario por id (ADMIN)")
    @GetMapping("/{id}")
    public UsuarioDto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear usuario con cualquier rol (ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioDto crear(@Valid @RequestBody UsuarioRequest req) {
        return service.crear(req);
    }

    @Operation(summary = "Actualizar usuario (ADMIN)")
    @PutMapping("/{id}")
    public UsuarioDto actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest req) {
        return service.actualizar(id, req);
    }

    @Operation(summary = "Eliminar usuario (ADMIN)", description = "No permite eliminar la propia cuenta (409)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, Authentication auth) {
        service.eliminar(id, auth.getName());
    }
}
