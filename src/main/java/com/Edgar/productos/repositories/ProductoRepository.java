package com.Edgar.productos.repositories;

import com.Edgar.productos.entities.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByNombreContainingIgnoreCase(String nombre);
    List<Producto> findByPrecioBetween(BigDecimal precioMin, BigDecimal precioMax);
    List<Producto> findByCategoriaNombreContainingIgnoreCase(String nombreCategoria);

    Optional<Producto> findFirstByOrderByPrecioDesc();
    Optional<Producto> findFirstByOrderByPrecioAsc();

    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreAndIdNot(String nombre, Long id);
}
