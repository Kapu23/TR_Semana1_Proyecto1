package com.Edgar.productos.dto;

import java.util.List;

public record CategoriaResponse(

        Long id,
        String nombre,
        List<String> productos
) {
}
