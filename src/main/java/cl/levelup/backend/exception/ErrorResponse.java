package cl.levelup.backend.exception;

import java.util.Map;

public record ErrorResponse(String timestamp, int status, String error, String mensaje, String ruta, Map<String, String> errores) {}
