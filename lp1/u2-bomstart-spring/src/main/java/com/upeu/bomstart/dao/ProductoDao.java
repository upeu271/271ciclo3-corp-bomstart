package com.upeu.bomstart.dao;

import com.upeu.bomstart.models.Producto;

import java.util.List;
import java.util.Optional;

/**
 * DAO (Data Access Object): el contrato de acceso a datos de Producto.
 *
 * El servicio solo conoce esta interfaz. Hay dos implementaciones intercambiables:
 *   - ProductoDaoJdbc: JDBC con JdbcTemplate, SQL escrito a mano (conexión nativa).
 *   - ProductoDaoJpa:  ORM con JPA/Hibernate a través de Spring Data (sin SQL).
 * Se elige con la propiedad bomstart.persistencia=jdbc | jpa en application.properties.
 *
 * Son los mismos nombres de api.js en la Unidad 1: cambia la implementación, no el contrato.
 */
public interface ProductoDao {

    // ---- Consultas (S6) ----
    List<Producto> listar();

    long contar();

    long contarActivos();

    long contarStockBajo(int limite);

    // ---- CRUD (S7) ----

    /** Busca por id. Optional obliga a pensar en el caso "no existe". */
    Optional<Producto> buscarPorId(Long id);

    /** ¿Otro producto ya usa este código? Al editar se excluye el propio id (puede ser null). */
    boolean existeCodigo(String codigo, Long excluirId);

    /** Inserta si id es null; si no, actualiza. Devuelve el producto con su id. */
    Producto guardar(Producto producto);

    void eliminar(Long id);

    // ---- Objetos relacionados (S9) ----

    /** Productos de una categoría, ordenados por nombre. */
    List<Producto> listarPorCategoria(Long categoriaId);

    /** Cuántos productos usan la categoría (para no eliminar una categoría en uso). */
    long contarPorCategoria(Long categoriaId);

    // ---- Operaciones del dominio (S10) ----

    /**
     * Descuenta stock SOLO si alcanza, en una sola sentencia:
     *   UPDATE productos SET stock = stock - ? WHERE id = ? AND stock >= ?
     * Devuelve false si no había stock suficiente (no se actualizó ninguna fila).
     * Así dos ventas simultáneas no pueden dejar el stock en negativo.
     */
    boolean descontarStock(Long productoId, int cantidad);
}
