package cl.levelup.backend;

import cl.levelup.backend.service.CalculadoraTotales;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculadoraTotalesTest {

    @Test
    void clienteNormalPagaSubtotalMasIva() {
        var t = CalculadoraTotales.calcular(10000, false);
        assertEquals(0, t.descuento());
        assertEquals(1900, t.impuesto());
        assertEquals(11900, t.total());
    }

    @Test
    void clienteDuocTieneVeintePorCientoYLuegoIva() {
        var t = CalculadoraTotales.calcular(10000, true);
        assertEquals(2000, t.descuento());
        assertEquals(1520, t.impuesto());   // 19% de 8000
        assertEquals(9520, t.total());
    }
}
