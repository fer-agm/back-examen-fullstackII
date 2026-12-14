package cl.levelup.backend.controller;

import cl.levelup.backend.dto.CategoriaDto;
import cl.levelup.backend.dto.CategoriaRequest;
import cl.levelup.backend.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "Categorías", description = "Lectura pública; crear, renombrar y eliminar solo ADMIN")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar categorías con cantidad de productos (público)")
    @GetMapping
    public List<CategoriaDto> listar() {
        return service.listar();
    }

    @Operation(summary = "Crear categoría (ADMIN)", description = "201 creada, 409 nombre repetido", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaDto crear(@Valid @RequestBody CategoriaRequest req) {
        return service.crear(req);
    }

    @Operation(summary = "Renombrar categoría (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/{id}")
    public CategoriaDto renombrar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest req) {
        return service.renombrar(id, req);
    }

    @Operation(summary = "Eliminar categoría (ADMIN)", description = "204, 404, 409 si tiene productos", security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
