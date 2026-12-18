package com.upeu.bomstart.services;

import com.upeu.bomstart.models.Categoria;

import java.util.List;

/** S9: servicio de categorías. */
public interface CategoriaService {

    List<Categoria> listar();

    Categoria buscar(Long id);

    /** Cuántos productos tiene la categoría. */
    long contarProductos(Long id);

    Categoria guardar(Categoria categoria);

    /** Elimina la categoría si no tiene productos (regla de asociación). */
    void eliminar(Long id);
}
