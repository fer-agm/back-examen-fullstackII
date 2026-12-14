package cl.levelup.backend.util;

import cl.levelup.backend.exception.SolicitudInvalidaException;

import java.time.LocalDate;
import java.time.Period;

/** Reglas de validación compartidas por los servicios (las anotaciones de los DTO cubren el formato). */
public final class Validaciones {
    /** Solo correos @duoc.cl, @profesor.duoc.cl y @gmail.com (requisito del cliente). */
    public static final String CORREO_REGEX = "(?i)^[A-Za-z0-9._%+-]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$";
    public static final String CORREO_MENSAJE = "Solo se permiten correos @duoc.cl, @profesor.duoc.cl o @gmail.com";
    public static final String RUN_REGEX = "^[0-9]{6,8}[0-9kK]$";

    private Validaciones() {}

    public static boolean esDuoc(String correo) {
        String c = correo.toLowerCase();
        return c.endsWith("@duoc.cl") || c.endsWith("@profesor.duoc.cl");
    }

    public static void validarRun(String run) {
        if (!RunUtil.esValido(run)) {
            throw new SolicitudInvalidaException("El RUN no es válido (sin puntos ni guion, con dígito verificador correcto)");
        }
    }

    /** La fecha de nacimiento es opcional; si viene, la persona debe ser mayor de 18 años. */
    public static void validarMayorDeEdad(LocalDate nacimiento) {
        if (nacimiento != null && Period.between(nacimiento, LocalDate.now()).getYears() < 18) {
            throw new SolicitudInvalidaException("Debes ser mayor de 18 años");
        }
    }

    public static void validarClave(String clave) {
        if (clave == null || clave.length() < 4 || clave.length() > 10) {
            throw new SolicitudInvalidaException("La contraseña debe tener entre 4 y 10 caracteres");
        }
    }
}
