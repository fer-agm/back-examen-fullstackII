package cl.levelup.backend.service;

/** Reglas de precio: descuento Duoc 20% + IVA 19% (los precios del catálogo son netos). */
public final class CalculadoraTotales {
    public static final double DESCUENTO_DUOC = 0.20;
    public static final double IVA = 0.19;

    public record Totales(int subtotal, int descuento, int impuesto, int total) {}

    private CalculadoraTotales() {}

    public static Totales calcular(int subtotal, boolean duoc) {
        int descuento = duoc ? (int) Math.round(subtotal * DESCUENTO_DUOC) : 0;
        int base = subtotal - descuento;
        int impuesto = (int) Math.round(base * IVA);
        return new Totales(subtotal, descuento, impuesto, base + impuesto);
    }
}
