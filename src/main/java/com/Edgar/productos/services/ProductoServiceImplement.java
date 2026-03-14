package com.Edgar.productos.services;

import com.Edgar.productos.dto.ProductoRequest;
import com.Edgar.productos.dto.ProductoResponse;
import com.Edgar.productos.entities.Categoria;
import com.Edgar.productos.entities.Producto;
import com.Edgar.productos.exceptions.RecursoNoEncontradoException;
import com.Edgar.productos.mappers.ProductoMapper;
import com.Edgar.productos.repositories.ProductoRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
@AllArgsConstructor
@Slf4j
public class ProductoServiceImplement implements ProductoService{
    private final ProductoRepository productoRepository;
    private final ProductoMapper productoMapper;
    private final CategoriaServiceImplement categoriaService;

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        log.info("Listado de todos los productos solicitados");
        return productoRepository.findAll().stream()
                .map(productoMapper::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> obtenerPorNombre(String nombre) {
        log.info("Listado de todos los productos por nombre: {}", nombre);
        return productoRepository.findByNombreContainingIgnoreCase(nombre).stream()
                .map(productoMapper::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> obtenerPorCategoria(String nombreCategoria) {
        log.info("Listado de los productos por categoría: {}", nombreCategoria);
        return productoRepository.findByCategoriaNombreContainingIgnoreCase(nombreCategoria).stream()
                .map(productoMapper::entityToResponse).toList();
    }

    @Override
    public List<ProductoResponse> obtenerPorRangoDePrecio(BigDecimal precioMin, BigDecimal precioMax) {
        log.info("Listado de productos por rango de precio: {} - {}", precioMin, precioMax);

        return productoRepository.findByPrecioBetween(precioMin, precioMax).stream()
                .map(productoMapper::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorId(Long id) {
        return productoMapper.entityToResponse(obtenerProductoOException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse obtenerProductoMasCaro() {
        log.info("Listando el producto más caro del stock");
        return productoRepository.findFirstByOrderByPrecioDesc()
                .map(productoMapper::entityToResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay productos en el stock"));
    }

    @Override
    public ProductoResponse obtenerProductoMasBarato() {
        log.info("Listando el producto más barato del stock");
        return productoRepository.findFirstByOrderByPrecioAsc()
                .map(productoMapper::entityToResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay productos en el stock"));
    }

    @Override
    @Transactional
    public ProductoResponse descuentoEnStock(Long id, Integer descuento) {
        Producto producto = obtenerProductoOException(id);

        validarCantidadStock(producto, descuento);

        log.info("Descontando {} producto(s) del stock", descuento);
        producto.setStock(producto.getStock() - descuento);

        return productoMapper.entityToResponse(productoRepository.save(producto));
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal obtenerPrecioTotalStock() {
        log.info("Calculando el precio total del stock");
        return productoRepository.findAll().stream()
                .map(producto -> producto.getPrecio()
                        .multiply(BigDecimal.valueOf(producto.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public ProductoResponse registrar(ProductoRequest request) {
        log.info("Registrando un nuevo producto: {}", request.nombre());
        validarStock(request.stock());
        validarProductoUnico(request.nombre());
        validarPrecio(request.precio());

        Categoria categoria = categoriaService.obtenerCategoriaOException(request.idCategoria());
        Producto producto = productoRepository.save(productoMapper.requestToEntity(request, categoria));

        log.info("Nuevo producto registrado: {}", producto.getNombre());

        return productoMapper.entityToResponse(producto);
    }

    @Override
    public ProductoResponse actualizar(ProductoRequest request, Long id) {
        Producto producto = obtenerProductoOException(id);

        log.info("Actualizando producto con id: {}", id);
        validarProductoUnicoActualizado(request.nombre(), id);

        producto.setNombre(request.nombre());
        producto.setStock(request.stock());
        producto.setPrecio(request.precio());

        Categoria categoria =  categoriaService.obtenerCategoriaOException(request.idCategoria());
        producto.setCategoria(categoria);

        log.info("Producto actualizado con id: {}", id);
        return productoMapper.entityToResponse(producto);
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando producto con id: {}", id);
        productoRepository.delete(obtenerProductoOException(id));
        log.info("Producto con id {} eliminada", id);
    }

    public Producto obtenerProductoOException(Long id) {
        log.info("Buscando producto con id: {}", id);
        return productoRepository.findById(id).orElseThrow( () ->
                new RecursoNoEncontradoException("Producto con el id: " + id + " no encontrado"));
    }




    private void validarProductoUnico(String nombre) {
        log.info("Validando nombre de producto único: {}", nombre);
        if (productoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un producto registrado con el nombre: " + nombre);
        }
    }

    private void validarProductoUnicoActualizado(String nombre, Long id) {
        log.info("Validando nombre de producto único al actualizar...");
        if (productoRepository.existsByNombreAndIdNot(nombre, id)) {
            throw new IllegalArgumentException("Ya existe un producto registrado con el nombre: " + nombre);
        }
    }

    private void validarStock(Integer stock) {
        log.info("Validando Stock");
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
    }

    private void validarCantidadStock( Producto producto, Integer descuento) {
        if (descuento < 0) {
            throw new IllegalArgumentException("El descuento no debe ser negativo");
        }

        if (producto.getStock() < descuento) {
            throw new IllegalArgumentException(
                    "Stock insuficiente para " + producto.getNombre() + ". Disponible en stock: " + producto.getStock()
            );
        }
    }

    private void validarPrecio(BigDecimal precio) {
        log.info("Validando el precio del producto");
        if (precio != null && precio.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
    }
}
