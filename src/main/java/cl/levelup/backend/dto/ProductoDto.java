package cl.levelup.backend.dto;

import java.math.BigDecimal;

public record ProductoDto(Long id, String codigo, String nombre, String descripcion, String origen,
                          BigDecimal precio, BigDecimal precioOferta, int stock, Integer stockCritico,
                          String imagen, String categoria) {}
