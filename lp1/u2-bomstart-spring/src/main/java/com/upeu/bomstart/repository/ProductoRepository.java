package com.upeu.bomstart.repository;

import com.upeu.bomstart.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repositorio de Spring Data JPA. Al extender JpaRepository ya tenemos findAll, findById,
 * save, deleteById, count... Spring crea la implementación al arrancar.
 *
 * Los métodos de abajo son consultas derivadas: Spring lee el nombre del método y genera el SQL.
 */
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    long countByStockLessThan(Integer limite);

    long countByActivoTrue();

    /** SELECT COUNT(*) > 0 ... WHERE codigo = ? */
    boolean existsByCodigo(String codigo);

    /** SELECT COUNT(*) > 0 ... WHERE codigo = ? AND id <> ?  (al editar) */
    boolean existsByCodigoAndIdNot(String codigo, Long id);

    /** S9: navega la asociación: ... WHERE p.categoria.id = ? ORDER BY p.nombre */
    List<Producto> findByCategoriaIdOrderByNombre(Long categoriaId);

    /** S9: SELECT COUNT(*) ... WHERE categoria_id = ? */
    long countByCategoriaId(Long categoriaId);

    /**
     * S10: actualización en bloque con JPQL. @Modifying indica que no es un SELECT;
     * devuelve cuántas filas cambió (0 si no alcanzaba el stock).
     * clearAutomatically: después del UPDATE se limpia el contexto para no leer stock viejo.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Producto p set p.stock = p.stock - :cantidad where p.id = :id and p.stock >= :cantidad")
    int descontarStock(@Param("id") Long id, @Param("cantidad") int cantidad);
}
