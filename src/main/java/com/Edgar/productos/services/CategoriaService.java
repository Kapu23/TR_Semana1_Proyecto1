package com.Edgar.productos.services;

import com.Edgar.productos.dto.CategoriaRequest;
import com.Edgar.productos.dto.CategoriaResponse;

import java.util.List;

public interface CategoriaService {

    List<CategoriaResponse> listar();
    List<CategoriaResponse> obtenerPorNombre(String nombre);

    CategoriaResponse obtenerPorId(Long id);
    CategoriaResponse registrar(CategoriaRequest request);
    CategoriaResponse actualizar(CategoriaRequest request, Long id);

    void eliminar(Long id);
}
