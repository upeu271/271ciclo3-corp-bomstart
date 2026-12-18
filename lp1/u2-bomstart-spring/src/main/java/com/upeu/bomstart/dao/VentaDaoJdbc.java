package com.upeu.bomstart.dao;

import com.upeu.bomstart.dto.VentaPorProducto;
import com.upeu.bomstart.models.DetalleVenta;
import com.upeu.bomstart.models.Producto;
import com.upeu.bomstart.models.Venta;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * S10: venta con JDBC. Guardar una venta son varias sentencias SQL (un INSERT de cabecera
 * y un INSERT por detalle); el servicio las envuelve en UNA transacción para que se
 * guarden todas o ninguna.
 */
@Repository
@ConditionalOnProperty(name = "bomstart.persistencia", havingValue = "jdbc")
public class VentaDaoJdbc implements VentaDao {

    private static final RowMapper<Venta> CABECERA = (fila, n) -> {
        Venta v = new Venta();
        v.setId(fila.getLong("id"));
        v.setFecha(fila.getTimestamp("fecha").toLocalDateTime());
        v.setCliente(fila.getString("cliente"));
        v.setTotal(fila.getBigDecimal("total"));
        v.setVendedor(fila.getString("vendedor"));
        return v;
    };

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insertarVenta;

    public VentaDaoJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insertarVenta = new SimpleJdbcInsert(jdbc)
                .withTableName("ventas")
                .usingColumns("fecha", "cliente", "total", "vendedor")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Venta guardar(Venta v) {
        // 1. Cabecera: INSERT INTO ventas (...) → id generado
        Map<String, Object> cabecera = new HashMap<>();
        cabecera.put("fecha", Timestamp.valueOf(v.getFecha()));
        cabecera.put("cliente", v.getCliente());
        cabecera.put("total", v.getTotal());
        cabecera.put("vendedor", v.getVendedor());
        v.setId(insertarVenta.executeAndReturnKey(cabecera).longValue());

        // 2. Detalles: un INSERT por línea, enviados juntos (batch)
        List<Object[]> lineas = v.getDetalles().stream()
                .map(d -> new Object[]{v.getId(), d.getProducto().getId(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()})
                .toList();
        jdbc.batchUpdate("""
                INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal)
                VALUES (?, ?, ?, ?, ?)""", lineas);
        return v;
    }

    @Override
    public Optional<Venta> buscarPorId(Long id) {
        Optional<Venta> venta = jdbc.query("SELECT id, fecha, cliente, total, vendedor FROM ventas WHERE id = ?", CABECERA, id)
                .stream().findFirst();
        venta.ifPresent(v -> jdbc.query("""
                SELECT d.id, d.cantidad, d.precio_unitario, d.subtotal, p.id AS producto_id, p.codigo, p.nombre
                  FROM detalle_venta d
                  JOIN productos p ON p.id = d.producto_id
                 WHERE d.venta_id = ?
                 ORDER BY d.id""", (fila, n) -> {
            Producto p = new Producto();
            p.setId(fila.getLong("producto_id"));
            p.setCodigo(fila.getString("codigo"));
            p.setNombre(fila.getString("nombre"));
            DetalleVenta d = new DetalleVenta();
            d.setId(fila.getLong("id"));
            d.setProducto(p);
            d.setCantidad(fila.getInt("cantidad"));
            d.setPrecioUnitario(fila.getBigDecimal("precio_unitario"));
            d.setSubtotal(fila.getBigDecimal("subtotal"));
            v.agregar(d);
            return d;
        }, id));
        return venta;
    }

    @Override
    public List<Venta> listar(LocalDateTime desde, LocalDateTime hasta) {
        return jdbc.query("""
                SELECT id, fecha, cliente, total, vendedor FROM ventas
                 WHERE fecha >= ? AND fecha < ?
                 ORDER BY fecha DESC, id DESC""", CABECERA, Timestamp.valueOf(desde), Timestamp.valueOf(hasta));
    }

    @Override
    public List<Venta> listarPorVendedor(LocalDateTime desde, LocalDateTime hasta, String vendedor) {
        return jdbc.query("""
                SELECT id, fecha, cliente, total, vendedor FROM ventas
                 WHERE fecha >= ? AND fecha < ? AND vendedor = ?
                 ORDER BY fecha DESC, id DESC""", CABECERA, Timestamp.valueOf(desde), Timestamp.valueOf(hasta), vendedor);
    }

    @Override
    public long sumarUnidades(LocalDateTime desde, LocalDateTime hasta) {
        Long total = jdbc.queryForObject("""
                SELECT COALESCE(SUM(d.cantidad), 0)
                  FROM detalle_venta d JOIN ventas v ON v.id = d.venta_id
                 WHERE v.fecha >= ? AND v.fecha < ?""", Long.class, Timestamp.valueOf(desde), Timestamp.valueOf(hasta));
        return total != null ? total : 0;
    }

    @Override
    public List<VentaPorProducto> productosMasVendidos(LocalDateTime desde, LocalDateTime hasta, int limite) {
        // GROUP BY junta las filas de cada producto; SUM y ORDER BY hacen el ranking
        return jdbc.query("""
                SELECT p.codigo, p.nombre, SUM(d.cantidad) AS unidades, SUM(d.subtotal) AS importe
                  FROM detalle_venta d
                  JOIN ventas v    ON v.id = d.venta_id
                  JOIN productos p ON p.id = d.producto_id
                 WHERE v.fecha >= ? AND v.fecha < ?
                 GROUP BY p.codigo, p.nombre
                 ORDER BY unidades DESC, importe DESC
                 LIMIT ?""",
                (fila, n) -> new VentaPorProducto(fila.getString("codigo"), fila.getString("nombre"),
                        fila.getLong("unidades"), fila.getBigDecimal("importe")),
                Timestamp.valueOf(desde), Timestamp.valueOf(hasta), limite);
    }
}
