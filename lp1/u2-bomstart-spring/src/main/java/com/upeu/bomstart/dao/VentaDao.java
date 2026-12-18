package com.upeu.bomstart.dao;

import com.upeu.bomstart.dto.VentaPorProducto;
import com.upeu.bomstart.models.Venta;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * S10: contrato de acceso a datos de la venta (cabecera y detalles) y de sus reportes.
 * Implementaciones: VentaDaoJdbc (SQL a mano) y VentaDaoJpa (ORM + JPQL).
 */
public interface VentaDao {

    /** Guarda la cabecera y todos sus detalles. Debe llamarse dentro de una transacción. */
    Venta guardar(Venta venta);

    /** La venta con sus detalles y productos, para la vista de detalle. */
    Optional<Venta> buscarPorId(Long id);

    /** Ventas del rango [desde, hasta), más recientes primero, SIN detalles (solo cabecera). */
    List<Venta> listar(LocalDateTime desde, LocalDateTime hasta);

    /** S14: las mismas ventas, solo las del vendedor indicado. */
    List<Venta> listarPorVendedor(LocalDateTime desde, LocalDateTime hasta, String vendedor);

    // ---- Reportes (agregaciones) ----

    /** Total de unidades vendidas en el rango. */
    long sumarUnidades(LocalDateTime desde, LocalDateTime hasta);

    /** Productos más vendidos en el rango, por unidades (mayor primero). */
    List<VentaPorProducto> productosMasVendidos(LocalDateTime desde, LocalDateTime hasta, int limite);
}
