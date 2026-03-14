package com.Edgar.productos.services;

import com.Edgar.productos.dto.CategoriaRequest;
import com.Edgar.productos.dto.CategoriaResponse;
import com.Edgar.productos.entities.Categoria;
import com.Edgar.productos.exceptions.RecursoNoEncontradoException;
import com.Edgar.productos.mappers.CategoriaMapper;
import com.Edgar.productos.repositories.CategoriaRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@AllArgsConstructor
@Slf4j
public class CategoriaServiceImplement implements CategoriaService {
    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        log.info("Listado de todas las categorias solicitadas");
        return categoriaRepository.findAll().stream()
                .map(categoriaMapper::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaResponse> obtenerPorNombre(String nombre) {
        return categoriaRepository.findByNombreContainingIgnoreCase(nombre).stream()
                .map(categoriaMapper::entityToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaResponse obtenerPorId(Long id) {
        return categoriaMapper.entityToResponse(obtenerCategoriaOException(id));
    }

    @Override
    public CategoriaResponse registrar(CategoriaRequest request) {
        log.info("Registrando nueva Categoría: {}", request.nombre());
        validarCategoriaUnica(request.nombre());

        Categoria categoria = categoriaRepository.save(categoriaMapper.requestToEntity(request));

        log.info("Nueva Categoría registrada: {}", categoria.getNombre());
        return categoriaMapper.entityToResponse(categoria);
    }

    @Override
    public CategoriaResponse actualizar(CategoriaRequest request, Long id) {
        Categoria categoria = obtenerCategoriaOException(id);

        log.info("Actualizando categoría con id: {}", id);

        validarCategoriaUnicaActualizada(request.nombre(), id);
        categoria.setNombre(request.nombre());

        log.info("Categoría actualizada con id: {}", id);
        return categoriaMapper.entityToResponse(categoria);
    }

    @Override
    public void eliminar(Long id) {

        Categoria categoria = obtenerCategoriaOException(id);
        log.info("Eliminando categoría con ID: {}", id);

        if (!categoria.getProductos().isEmpty()) {
            log.warn("Fallo al eliminar: La categoría '{}' tiene productos asociados", categoria.getNombre());
            throw new IllegalArgumentException("No se puede eliminar la categoría porque tiene productos.");
        }

        categoriaRepository.delete(categoria);
        log.info("Categoría eliminada exitosamente");

    }


    public Categoria obtenerCategoriaOException(Long id) {
        log.info("Buscando Categoria con id: {}", id);
        return categoriaRepository.findById(id).orElseThrow( () ->
                new RecursoNoEncontradoException("Categoria no encontrada con el id: " + id));
    }

    private void validarCategoriaUnica(String nombre) {
        log.info("Validando categoria unica...");
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)){
            throw new IllegalArgumentException("Ya existe una categoria registrada con el nombre " + nombre);
        }
    }

    private void validarCategoriaUnicaActualizada(String nombre, Long id) {
        log.info("Validando categoria unica...");
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)){
            throw new IllegalArgumentException("Ya existe una categoria registrada con el nombre " + nombre);
        }
    }
}
