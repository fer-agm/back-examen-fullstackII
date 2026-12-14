package cl.levelup.backend.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank(message = "El código es obligatorio") @Size(min = 3, max = 30, message = "El código debe tener entre 3 y 30 caracteres") String codigo,
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre admite máximo 100 caracteres") String nombre,
        @Size(max = 500, message = "La descripción admite máximo 500 caracteres") String descripcion,
        @Size(max = 150, message = "El origen admite máximo 150 caracteres") String origen,
        @NotNull(message = "El precio es obligatorio") @DecimalMin(value = "0.0", message = "El precio no puede ser negativo (0 = producto FREE)") BigDecimal precio,
        @DecimalMin(value = "0.0", inclusive = false, message = "El precio de oferta debe ser mayor a 0") BigDecimal precioOferta,
        @NotNull(message = "El stock es obligatorio") @Min(value = 0, message = "El stock no puede ser negativo") Integer stock,
        @Min(value = 0, message = "El stock crítico no puede ser negativo") Integer stockCritico,
        String imagen,
        @NotBlank(message = "La categoría es obligatoria") String categoria) {}
