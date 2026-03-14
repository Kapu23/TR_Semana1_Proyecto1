package com.Edgar.productos.controllers;

import com.Edgar.productos.dto.CategoriaRequest;
import com.Edgar.productos.dto.CategoriaResponse;
import com.Edgar.productos.services.CategoriaService;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/categorias")
@AllArgsConstructor
@Validated
public class CategoriaController {

    private final CategoriaService categoriaService;
    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> listar() {
        return ResponseEntity.ok(categoriaService.listar());
    }

    @GetMapping("/nombre")
    public ResponseEntity<List<CategoriaResponse>> obtenerPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(categoriaService.obtenerPorNombre(nombre));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponse> obtenerPorId(
            @PathVariable @Positive(message = "El id debe ser positivo") Long id) {
        return ResponseEntity.ok(categoriaService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<CategoriaResponse> registrar(
            @Validated @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.registrar(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponse> actualizar(
            @Validated @RequestBody CategoriaRequest request,
            @PathVariable @Positive(message = "El id debe ser positivo") Long id) {
        return ResponseEntity.ok(categoriaService.actualizar(request, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable @Positive(message = "El id debe ser positivo") Long id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
