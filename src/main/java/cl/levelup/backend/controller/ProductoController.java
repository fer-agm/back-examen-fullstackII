package cl.levelup.backend.controller;

import cl.levelup.backend.dto.ProductoDto;
import cl.levelup.backend.dto.ProductoRequest;
import cl.levelup.backend.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Catálogo. Lectura pública; crear, editar y eliminar solo ADMIN")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @Operation(summary = "Listar productos (público)")
    @GetMapping
    public List<ProductoDto> listar() {
        return service.listar();
    }

    @Operation(summary = "Productos con stock crítico (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/criticos")
    public List<ProductoDto> criticos() {
        return service.criticos();
    }

    @Operation(summary = "Detalle de un producto por código (público)", description = "200 OK, 404 si no existe")
    @GetMapping("/{codigo}")
    public ProductoDto obtener(@PathVariable String codigo) {
        return service.obtener(codigo);
    }

    @Operation(summary = "Crear producto (ADMIN)", description = "201 creado, 400 datos inválidos, 409 código repetido", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoDto crear(@Valid @RequestBody ProductoRequest req) {
        return service.crear(req);
    }

    @Operation(summary = "Actualizar producto (ADMIN)", description = "200 OK, 400 datos inválidos, 404 no encontrado", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/{codigo}")
    public ProductoDto actualizar(@PathVariable String codigo, @Valid @RequestBody ProductoRequest req) {
        return service.actualizar(codigo, req);
    }

    @Operation(summary = "Eliminar producto (ADMIN)", description = "204 sin contenido, 404 no encontrado, 409 si tiene ventas", security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String codigo) {
        service.eliminar(codigo);
    }
}
