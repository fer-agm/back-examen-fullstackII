package cl.levelup.backend.dto;

import java.time.LocalDate;

public record UsuarioDto(Long id, String run, String nombre, String apellidos, String correo, LocalDate fechaNacimiento,
                         String rol, int puntos, boolean duoc, String region, String comuna, String direccion) {}
