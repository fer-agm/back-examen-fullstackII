package cl.levelup.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

/** Pasarela de pago simulada. La tasa de aprobación se configura con app.pago.tasa-exito (0 a 1). */
@Service
public class PagoService {

    private final double tasaExito;

    public PagoService(@Value("${app.pago.tasa-exito}") double tasaExito) {
        this.tasaExito = tasaExito;
    }

    public boolean procesar(int monto) {
        return ThreadLocalRandom.current().nextDouble() < tasaExito;
    }
}
