package com.Edgar.productos.services;

import com.Edgar.productos.dto.ProductoRequest;
import com.Edgar.productos.dto.ProductoResponse;
import com.Edgar.productos.entities.Producto;

import java.math.BigDecimal;
import java.util.List;

public interface ProductoService {

    List<ProductoResponse> listar();
    List<ProductoResponse> obtenerPorNombre(String nombre);
    List<ProductoResponse> obtenerPorCategoria(String nombreCategoria);
    List<ProductoResponse> obtenerPorRangoDePrecio(BigDecimal precioMin, BigDecimal precioMax);

    ProductoResponse obtenerPorId(Long id);
    ProductoResponse obtenerProductoMasCaro();
    ProductoResponse obtenerProductoMasBarato();
    ProductoResponse descuentoEnStock(Long id, Integer descuento);

    BigDecimal obtenerPrecioTotalStock();

    ProductoResponse registrar(ProductoRequest request);
    ProductoResponse actualizar(ProductoRequest request, Long id);

    void eliminar(Long id);
}
