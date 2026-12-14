package cl.levelup.backend;

import cl.levelup.backend.util.RunUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RunUtilTest {

    @Test
    void aceptaRunConDigitoVerificadorCorrecto() {
        assertTrue(RunUtil.esValido("111111111"));
        assertTrue(RunUtil.esValido("123456785"));
        assertTrue(RunUtil.esValido("190110222"));
    }

    @Test
    void aceptaDigitoVerificadorKEnMinuscula() {
        // 10000013-K es un RUN válido (dígito verificador K)
        assertTrue(RunUtil.esValido("10000013K"));
        assertTrue(RunUtil.esValido("10000013k"));
    }

    @Test
    void rechazaDigitoVerificadorIncorrecto() {
        assertFalse(RunUtil.esValido("111111112"));
        assertFalse(RunUtil.esValido("19011022K"));
    }

    @Test
    void rechazaFormatoInvalido() {
        assertFalse(RunUtil.esValido(null));
        assertFalse(RunUtil.esValido("12.345.678-5"));  // con puntos y guion
        assertFalse(RunUtil.esValido("12345"));         // muy corto
        assertFalse(RunUtil.esValido("1234567890"));    // muy largo
        assertFalse(RunUtil.esValido("abcdefgh1"));
    }
}
