package com.upeu.bomstart.dao;

import com.upeu.bomstart.models.Categoria;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** S9: DAO de categorías con JDBC (SQL escrito a mano). */
@Repository
@ConditionalOnProperty(name = "bomstart.persistencia", havingValue = "jdbc")
public class CategoriaDaoJdbc implements CategoriaDao {

    private static final RowMapper<Categoria> MAPEADOR = (fila, n) -> {
        Categoria c = new Categoria();
        c.setId(fila.getLong("id"));
        c.setNombre(fila.getString("nombre"));
        c.setDescripcion(fila.getString("descripcion"));
        return c;
    };

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insertar;

    public CategoriaDaoJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insertar = new SimpleJdbcInsert(jdbc)
                .withTableName("categorias")
                .usingColumns("nombre", "descripcion")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Categoria> listar() {
        return jdbc.query("SELECT id, nombre, descripcion FROM categorias ORDER BY nombre", MAPEADOR);
    }

    @Override
    public Optional<Categoria> buscarPorId(Long id) {
        return jdbc.query("SELECT id, nombre, descripcion FROM categorias WHERE id = ?", MAPEADOR, id)
                .stream().findFirst();
    }

    @Override
    public boolean existeNombre(String nombre, Long excluirId) {
        Long total = (excluirId == null)
                ? jdbc.queryForObject("SELECT COUNT(*) FROM categorias WHERE LOWER(nombre) = LOWER(?)", Long.class, nombre)
                : jdbc.queryForObject("SELECT COUNT(*) FROM categorias WHERE LOWER(nombre) = LOWER(?) AND id <> ?", Long.class, nombre, excluirId);
        return total != null && total > 0;
    }

    @Override
    public Categoria guardar(Categoria c) {
        if (c.getId() == null) {
            Number id = insertar.executeAndReturnKey(Map.of(
                    "nombre", c.getNombre(),
                    "descripcion", c.getDescripcion() == null ? "" : c.getDescripcion()));
            c.setId(id.longValue());
        } else {
            jdbc.update("UPDATE categorias SET nombre = ?, descripcion = ? WHERE id = ?",
                    c.getNombre(), c.getDescripcion(), c.getId());
        }
        return c;
    }

    @Override
    public void eliminar(Long id) {
        jdbc.update("DELETE FROM categorias WHERE id = ?", id);
    }
}
