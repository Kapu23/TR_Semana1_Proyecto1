package com.Edgar.productos.mappers;

import com.Edgar.productos.dto.CategoriaRequest;
import com.Edgar.productos.dto.CategoriaResponse;
import com.Edgar.productos.entities.Categoria;
import com.Edgar.productos.entities.Producto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategoriaMapper {

    public Categoria requestToEntity(CategoriaRequest request) {
        if (request == null) return null;

        return Categoria.builder()
                .nombre(request.nombre())
                .build();
    }

    public CategoriaResponse entityToResponse(Categoria entity) {
        if (entity == null) return null;

        List<String> nombresProductos =  (entity.getProductos() == null) ? List.of() : entity.getProductos().stream()
                .map(Producto::getNombre)
                .toList();

        return  new CategoriaResponse(
                entity.getId(),
                entity.getNombre(),
                nombresProductos
        );
    }
}
