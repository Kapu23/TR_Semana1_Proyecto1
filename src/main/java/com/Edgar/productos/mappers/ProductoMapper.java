package com.Edgar.productos.mappers;

import com.Edgar.productos.dto.ProductoRequest;
import com.Edgar.productos.dto.ProductoResponse;
import com.Edgar.productos.entities.Categoria;
import com.Edgar.productos.entities.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public Producto requestToEntity(ProductoRequest request) {
        if (request == null) return null;

        return Producto.builder()
                .nombre(request.nombre())
                .precio(request.precio())
                .stock(request.stock())
                .build();
    }

    public Producto requestToEntity(ProductoRequest request, Categoria categoria){
        if (request == null) return null;

        Producto producto = requestToEntity(request);
        producto.setCategoria(categoria);
        return producto;
    }

    public ProductoResponse entityToResponse(Producto entity){
        if(entity == null) return null;

        return new ProductoResponse(
                entity.getId(),
                entity.getNombre(),
                entity.getStock(),
                entity.getPrecio(),
                entity.getCategoria().getNombre()
        );
    }
}
