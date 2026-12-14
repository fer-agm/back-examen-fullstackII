package cl.levelup.backend.controller;

import cl.levelup.backend.dto.BoletaDtos.BoletaDto;
import cl.levelup.backend.dto.BoletaDtos.CheckoutRequest;
import cl.levelup.backend.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas (órdenes)", description = "Checkout y consulta de órdenes. Lista completa: ADMIN y VENDEDOR")
@SecurityRequirement(name = "bearerAuth")
public class BoletaController {

    private final BoletaService service;

    public BoletaController(BoletaService service) {
        this.service = service;
    }

    @Operation(summary = "Checkout: crear boleta y procesar pago",
            description = "Calcula descuento + IVA con precios de la BD. 201 con estado EXITOSA o FALLIDA (pago rechazado, sin tocar stock). 400 datos inválidos, 409 stock insuficiente.")
    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public BoletaDto checkout(Authentication auth, @Valid @RequestBody CheckoutRequest req) {
        return service.checkout(auth.getName(), req);
    }

    @Operation(summary = "Listar todas las órdenes (ADMIN, VENDEDOR)", description = "Filtro opcional ?correo= para el historial de un usuario")
    @GetMapping
    public List<BoletaDto> listar(@RequestParam(required = false) String correo) {
        return service.listar(correo);
    }

    @Operation(summary = "Mis órdenes (usuario autenticado)")
    @GetMapping("/mias")
    public List<BoletaDto> mias(Authentication auth) {
        return service.mias(auth.getName());
    }

    @Operation(summary = "Detalle de una orden por número", description = "ADMIN y VENDEDOR cualquiera; CLIENTE solo las suyas (403)")
    @GetMapping("/{numero}")
    public BoletaDto obtener(@PathVariable String numero, Authentication auth) {
        boolean staff = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_VENDEDOR"));
        return service.obtener(numero, auth.getName(), staff);
    }
}
