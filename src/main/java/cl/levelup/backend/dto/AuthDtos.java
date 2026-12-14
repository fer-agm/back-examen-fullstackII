package cl.levelup.backend.dto;

import cl.levelup.backend.util.Validaciones;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class AuthDtos {
    public record LoginRequest(
            @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo inválido") @Size(max = 100, message = "El correo admite máximo 100 caracteres") String correo,
            @NotBlank(message = "La contraseña es obligatoria") String password) {}

    public record RegistroRequest(
            @NotBlank(message = "El RUN es obligatorio") @Pattern(regexp = Validaciones.RUN_REGEX, message = "El RUN debe tener de 7 a 9 caracteres, sin puntos ni guion") String run,
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "El nombre admite máximo 50 caracteres") String nombre,
            @NotBlank(message = "Los apellidos son obligatorios") @Size(max = 100, message = "Los apellidos admiten máximo 100 caracteres") String apellidos,
            @NotBlank(message = "El correo es obligatorio") @Size(max = 100, message = "El correo admite máximo 100 caracteres")
            @Pattern(regexp = Validaciones.CORREO_REGEX, message = Validaciones.CORREO_MENSAJE) String correo,
            @NotBlank(message = "La contraseña es obligatoria") @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres") String password,
            @Past(message = "La fecha de nacimiento debe ser pasada") LocalDate fechaNacimiento,
            @Size(max = 100, message = "La región admite máximo 100 caracteres") String region,
            @Size(max = 100, message = "La comuna admite máximo 100 caracteres") String comuna,
            @NotBlank(message = "La dirección es obligatoria") @Size(max = 300, message = "La dirección admite máximo 300 caracteres") String direccion,
            String codigoReferido) {}

    public record RefreshRequest(@NotBlank(message = "El token de renovación es obligatorio") String refreshToken) {}

    /** token = acceso (corta duración); refreshToken = renovación (larga duración). */
    public record AuthResponse(String token, String refreshToken, UsuarioDto usuario) {}
}
