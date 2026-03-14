package com.Edgar.productos.controllers;

import com.Edgar.productos.dto.ProductoRequest;
import com.Edgar.productos.dto.ProductoResponse;
import com.Edgar.productos.services.ProductoService;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@AllArgsConstructor
@Validated
public class ProductoController {

    private final ProductoService productoService;
    @GetMapping
    public ResponseEntity<List<ProductoResponse>> listar() {
        return ResponseEntity.ok(productoService.listar());
    }

    @GetMapping("/nombre")
    public ResponseEntity<List<ProductoResponse>> obtenerPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(productoService.obtenerPorNombre(nombre));
    }

    @GetMapping("/categoria")
    public ResponseEntity<List<ProductoResponse>> obtenerPorCategoria(@RequestParam String nombreCategoria) {
        return ResponseEntity.ok(productoService.obtenerPorCategoria(nombreCategoria));
    }

    @GetMapping("/precio-rango")
    public ResponseEntity<List<ProductoResponse>> obtenerPorRangoDePrecio(
            @RequestParam BigDecimal precioMin, BigDecimal precioMax) {

        if (precioMax.compareTo(precioMin) < 0) {
            throw new IllegalArgumentException("El precio máximo (" + precioMax +
                    ") no puede ser menor al precio mínimo (" + precioMin + ")");
        }

        return ResponseEntity.ok(productoService.obtenerPorRangoDePrecio(precioMin, precioMax));
    }

    @GetMapping("/{id}")
    public  ResponseEntity<ProductoResponse> obtenerPorId( @PathVariable @Positive Long id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    @GetMapping("/precio-mas-caro")
    public ResponseEntity<ProductoResponse> obtenerProductoMasCaro() {
        return ResponseEntity.ok(productoService.obtenerProductoMasCaro());
    }

    @GetMapping("/precio-mas-barato")
    public ResponseEntity<ProductoResponse> obtenerProductoMasBarato() {
        return ResponseEntity.ok(productoService.obtenerProductoMasBarato());
    }

    @GetMapping("/precio-total-stock")
    public ResponseEntity<BigDecimal> obtenerPrecioTotalStock() {
        return ResponseEntity.ok(productoService.obtenerPrecioTotalStock());
    }

    @PostMapping
    public ResponseEntity<ProductoResponse>registrar(@Validated @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.registrar(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponse> actualizar(
            @Validated @RequestBody ProductoRequest request,
            @PathVariable @Positive(message = "El id debe ser positivo") Long id) {
        return ResponseEntity.ok(productoService.actualizar(request, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable @Positive(message = "El id debe ser positivo") Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/id-producto/{id}/descuento/{descuento}")
    public  ResponseEntity<ProductoResponse> descuentoEnStock(
            @PathVariable Long id,
            @PathVariable Integer descuento
    ) {

        ProductoResponse response = productoService.descuentoEnStock(id, descuento);

        return ResponseEntity.ok(response);
    }
}
