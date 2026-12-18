package com.upeu.bomstart.dao;

import com.upeu.bomstart.models.Categoria;
import com.upeu.bomstart.models.Producto;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * DAO con JDBC (conexión nativa). Escribimos el SQL y convertimos cada fila del ResultSet
 * en un objeto Producto con un RowMapper. Control total del SQL; más código.
 *
 * Se activa con: bomstart.persistencia=jdbc
 */
@Repository
@ConditionalOnProperty(name = "bomstart.persistencia", havingValue = "jdbc")
public class ProductoDaoJdbc implements ProductoDao {

    /**
     * S9: cada producto se lee junto con su categoría con un JOIN.
     * Los alias (c.nombre AS categoria_nombre) evitan que choquen las columnas con el mismo nombre.
     */
    private static final String SELECT = """
            SELECT p.id, p.codigo, p.nombre, p.descripcion, p.precio, p.stock, p.activo, p.creado,
                   c.id AS categoria_id, c.nombre AS categoria_nombre
              FROM productos p
              JOIN categorias c ON c.id = p.categoria_id
            """;

    /** Convierte una fila de la tabla "productos" en un objeto Producto. */
    private static final RowMapper<Producto> MAPEADOR = (fila, numero) -> {
        Producto p = new Producto();
        p.setId(fila.getLong("id"));
        p.setCodigo(fila.getString("codigo"));
        p.setNombre(fila.getString("nombre"));
        p.setDescripcion(fila.getString("descripcion"));
        p.setPrecio(fila.getBigDecimal("precio"));
        p.setStock(fila.getInt("stock"));
        p.setActivo(fila.getBoolean("activo"));
        Date creado = fila.getDate("creado");
        p.setCreado(creado != null ? creado.toLocalDate() : null);
        Categoria c = new Categoria(fila.getLong("categoria_id"));
        c.setNombre(fila.getString("categoria_nombre"));
        p.setCategoria(c);
        return p;
    };

    private final JdbcTemplate jdbc;

    /** Arma el INSERT y nos devuelve el id que generó AUTO_INCREMENT. */
    private final SimpleJdbcInsert insertar;

    public ProductoDaoJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insertar = new SimpleJdbcInsert(jdbc)
                .withTableName("productos")
                .usingColumns("codigo", "nombre", "descripcion", "precio", "stock", "activo", "creado", "categoria_id")
                .usingGeneratedKeyColumns("id");
    }

    // ---------------------------------------------------------------- consultas (S6)

    @Override
    public List<Producto> listar() {
        return jdbc.query(SELECT + " ORDER BY p.nombre", MAPEADOR);
    }

    @Override
    public long contar() {
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM productos", Long.class);
        return total != null ? total : 0;
    }

    @Override
    public long contarActivos() {
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM productos WHERE activo = TRUE", Long.class);
        return total != null ? total : 0;
    }

    @Override
    public long contarStockBajo(int limite) {
        // El ? es un parámetro: JDBC lo envía aparte del SQL (evita inyección SQL)
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM productos WHERE stock < ?", Long.class, limite);
        return total != null ? total : 0;
    }

    // ---------------------------------------------------------------- CRUD (S7)

    @Override
    public Optional<Producto> buscarPorId(Long id) {
        // query devuelve una lista (vacía si no hay fila); así evitamos la excepción de queryForObject
        List<Producto> filas = jdbc.query(SELECT + " WHERE p.id = ?", MAPEADOR, id);
        return filas.stream().findFirst();
    }

    @Override
    public boolean existeCodigo(String codigo, Long excluirId) {
        Long total = (excluirId == null)
                ? jdbc.queryForObject("SELECT COUNT(*) FROM productos WHERE codigo = ?", Long.class, codigo)
                : jdbc.queryForObject("SELECT COUNT(*) FROM productos WHERE codigo = ? AND id <> ?", Long.class, codigo, excluirId);
        return total != null && total > 0;
    }

    @Override
    public Producto guardar(Producto p) {
        if (p.getId() == null) {
            // INSERT: SimpleJdbcInsert arma "INSERT INTO productos (...) VALUES (?, ?, ...)"
            Map<String, Object> valores = new HashMap<>();
            valores.put("codigo", p.getCodigo());
            valores.put("nombre", p.getNombre());
            valores.put("descripcion", p.getDescripcion());
            valores.put("precio", p.getPrecio());
            valores.put("stock", p.getStock());
            valores.put("activo", p.getActivo());
            valores.put("creado", p.getCreado() != null ? Date.valueOf(p.getCreado()) : null);
            valores.put("categoria_id", p.getCategoria().getId());
            Number id = insertar.executeAndReturnKey(valores);
            p.setId(id.longValue());
        } else {
            // UPDATE: no se cambia la fecha de registro
            jdbc.update("""
                    UPDATE productos
                       SET codigo = ?, nombre = ?, descripcion = ?, precio = ?, stock = ?, activo = ?, categoria_id = ?
                     WHERE id = ?""",
                    p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                    p.getStock(), p.getActivo(), p.getCategoria().getId(), p.getId());
        }
        return p;
    }

    @Override
    public void eliminar(Long id) {
        jdbc.update("DELETE FROM productos WHERE id = ?", id);
    }

    // ---------------------------------------------------------------- objetos relacionados (S9)

    @Override
    public List<Producto> listarPorCategoria(Long categoriaId) {
        return jdbc.query(SELECT + " WHERE p.categoria_id = ? ORDER BY p.nombre", MAPEADOR, categoriaId);
    }

    @Override
    public long contarPorCategoria(Long categoriaId) {
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM productos WHERE categoria_id = ?", Long.class, categoriaId);
        return total != null ? total : 0;
    }

    // ---------------------------------------------------------------- operaciones del dominio (S10)

    @Override
    public boolean descontarStock(Long productoId, int cantidad) {
        int filas = jdbc.update("UPDATE productos SET stock = stock - ? WHERE id = ? AND stock >= ?",
                cantidad, productoId, cantidad);
        return filas == 1;
    }
}
