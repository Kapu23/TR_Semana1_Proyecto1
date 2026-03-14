package com.Edgar.productos.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductoRequest(

        @NotBlank(message = "El nombre es requerido")
        @Size(min = 1, max = 50, message = "El nombre debe tener entre 1 y 50 caracteres")
        String nombre,

        @NotNull(message = "El stock es requerido")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        @NotNull(message = "El precio es requerido")
        @Positive(message = "El precio no debe ser negativo")
        @Digits(integer = 9, fraction = 2, message = "El precio maximo es de 999,999,999 con 2 decimales")
        BigDecimal precio,

        @NotNull(message = "El ID de la categoria es requerido")
        @Positive(message = "El ID de la categoria debe ser positivo")
        Long idCategoria
) {
}
