package cl.levelup.backend.dto;

import cl.levelup.backend.model.Rol;
import cl.levelup.backend.util.Validaciones;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/** Crear/editar usuarios (solo ADMIN). En edición la contraseña es opcional (se valida 4 a 10 en el servicio). */
public record UsuarioRequest(
        @NotBlank(message = "El RUN es obligatorio") @Pattern(regexp = Validaciones.RUN_REGEX, message = "El RUN debe tener de 7 a 9 caracteres, sin puntos ni guion") String run,
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "El nombre admite máximo 50 caracteres") String nombre,
        @NotBlank(message = "Los apellidos son obligatorios") @Size(max = 100, message = "Los apellidos admiten máximo 100 caracteres") String apellidos,
        @NotBlank(message = "El correo es obligatorio") @Size(max = 100, message = "El correo admite máximo 100 caracteres")
        @Pattern(regexp = Validaciones.CORREO_REGEX, message = Validaciones.CORREO_MENSAJE) String correo,
        String password,
        @Past(message = "La fecha de nacimiento debe ser pasada") LocalDate fechaNacimiento,
        @NotNull(message = "El rol es obligatorio") Rol rol,
        @Min(value = 0, message = "Los puntos no pueden ser negativos") Integer puntos,
        @Size(max = 100, message = "La región admite máximo 100 caracteres") String region,
        @Size(max = 100, message = "La comuna admite máximo 100 caracteres") String comuna,
        @NotBlank(message = "La dirección es obligatoria") @Size(max = 300, message = "La dirección admite máximo 300 caracteres") String direccion) {}
