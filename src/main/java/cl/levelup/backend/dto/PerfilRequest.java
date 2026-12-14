package cl.levelup.backend.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record PerfilRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "El nombre admite máximo 50 caracteres") String nombre,
        @NotBlank(message = "Los apellidos son obligatorios") @Size(max = 100, message = "Los apellidos admiten máximo 100 caracteres") String apellidos,
        @Past(message = "La fecha de nacimiento debe ser pasada") LocalDate fechaNacimiento,
        @Size(max = 100, message = "La región admite máximo 100 caracteres") String region,
        @Size(max = 100, message = "La comuna admite máximo 100 caracteres") String comuna,
        @NotBlank(message = "La dirección es obligatoria") @Size(max = 300, message = "La dirección admite máximo 300 caracteres") String direccion,
        String passwordActual,
        String passwordNueva) {}
