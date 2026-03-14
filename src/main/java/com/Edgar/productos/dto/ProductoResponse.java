package com.Edgar.productos.dto;

import java.math.BigDecimal;

public record ProductoResponse(

        Long id,
        String nombre,
        Integer stock,
        BigDecimal precio,
        String categoria
) {
}
