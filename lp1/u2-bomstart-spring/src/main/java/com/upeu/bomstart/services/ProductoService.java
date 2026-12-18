package com.upeu.bomstart.services;

import com.upeu.bomstart.models.Producto;

import java.util.List;

/**
 * Servicio: aquí viven las reglas de negocio. El controlador depende de esta interfaz,
 * no de la implementación ni del DAO.
 */
public interface ProductoService {

    // ---- Consultas (S6) ----
    List<Producto> listar();

    long contar();

    long contarActivos();

    long contarStockBajo();

    // ---- CRUD (S7) ----

    /** Devuelve el producto o lanza RecursoNoEncontradoException. */
    Producto buscar(Long id);

    /** Registra o actualiza aplicando las reglas de negocio. Puede lanzar ReglaNegocioException. */
    Producto guardar(Producto producto);

    /** Elimina el producto o lanza RecursoNoEncontradoException. */
    void eliminar(Long id);

    // ---- Objetos relacionados (S9) ----

    /** Productos de una categoría (la categoría debe existir). */
    List<Producto> listarPorCategoria(Long categoriaId);
}
