package com.Edgar.productos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(

        @NotBlank(message = "El nombre es requerido")
        @Size(min = 1, max = 50, message = "El nombre debe ser representativo a una categoría")
        String nombre

//        @NotBlank(message = "La descrición es requerida")
//        @Size(min = 2, max = 50, message = "Describe brevemente la categoría")
//        String descripcion
) {
}
