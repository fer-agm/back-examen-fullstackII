package cl.levelup.backend.util;

/** Validación de RUN chileno sin puntos ni guion (ej: 190110222): 7 a 9 caracteres y dígito verificador módulo 11. */
public final class RunUtil {
    private RunUtil() {}

    public static String normalizar(String run) {
        return run == null ? null : run.trim().toUpperCase();
    }

    public static boolean esValido(String run) {
        if (run == null || !run.matches("^[0-9]{6,8}[0-9kK]$")) return false;
        String cuerpo = run.substring(0, run.length() - 1);
        char dv = Character.toUpperCase(run.charAt(run.length() - 1));
        int suma = 0, mult = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * mult;
            mult = (mult == 7) ? 2 : mult + 1;
        }
        int resto = 11 - (suma % 11);
        char esperado = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) ('0' + resto);
        return dv == esperado;
    }
}
