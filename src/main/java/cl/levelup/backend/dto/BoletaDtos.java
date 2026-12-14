package cl.levelup.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class BoletaDtos {
    public record ClienteDto(
            @NotBlank(message = "El nombre es obligatorio") String nombre,
            @NotBlank(message = "Los apellidos son obligatorios") String apellidos,
            @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo inválido") String correo) {}

    public record DireccionDto(
            @NotBlank(message = "La calle es obligatoria") String calle,
            String departamento,
            @NotBlank(message = "La región es obligatoria") String region,
            @NotBlank(message = "La comuna es obligatoria") String comuna,
            String indicaciones) {}

    public record ItemRequest(
            @NotBlank(message = "El código del producto es obligatorio") String codigo,
            @Min(value = 1, message = "La cantidad mínima es 1") int cantidad) {}

    public record CheckoutRequest(
            @NotNull(message = "Los datos del cliente son obligatorios") @Valid ClienteDto cliente,
            @NotNull(message = "La dirección de entrega es obligatoria") @Valid DireccionDto direccion,
            @NotEmpty(message = "El carrito está vacío") List<@Valid ItemRequest> items) {}

    public record DetalleDto(String codigo, String nombre, String imagen, BigDecimal precio, int cantidad, BigDecimal subtotal) {}

    public record BoletaDto(Long id, String numero, LocalDateTime fecha, String estado,
                            String usuarioCorreo, ClienteDto cliente, DireccionDto direccion,
                            List<DetalleDto> items, int subtotal, int descuento, int impuesto, int total) {}
}
