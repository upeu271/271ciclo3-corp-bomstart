package com.upeu.bomstart.dao;

import com.upeu.bomstart.models.Rol;
import com.upeu.bomstart.models.Usuario;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** S13: DAO de usuarios con JDBC. El rol se guarda como texto (ADMIN, VENDEDOR). */
@Repository
@ConditionalOnProperty(name = "bomstart.persistencia", havingValue = "jdbc")
public class UsuarioDaoJdbc implements UsuarioDao {

    private static final String SELECT = "SELECT id, username, password, nombre, rol, activo FROM usuarios";

    private static final RowMapper<Usuario> MAPEADOR = (fila, n) -> {
        Usuario u = new Usuario();
        u.setId(fila.getLong("id"));
        u.setUsername(fila.getString("username"));
        u.setPassword(fila.getString("password"));
        u.setNombre(fila.getString("nombre"));
        u.setRol(Rol.valueOf(fila.getString("rol")));
        u.setActivo(fila.getBoolean("activo"));
        return u;
    };

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insertar;

    public UsuarioDaoJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insertar = new SimpleJdbcInsert(jdbc)
                .withTableName("usuarios")
                .usingColumns("username", "password", "nombre", "rol", "activo")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Usuario> listar() {
        return jdbc.query(SELECT + " ORDER BY username", MAPEADOR);
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return jdbc.query(SELECT + " WHERE id = ?", MAPEADOR, id).stream().findFirst();
    }

    @Override
    public Optional<Usuario> buscarPorUsername(String username) {
        return jdbc.query(SELECT + " WHERE username = ?", MAPEADOR, username).stream().findFirst();
    }

    @Override
    public boolean existeUsername(String username) {
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM usuarios WHERE username = ?", Long.class, username);
        return total != null && total > 0;
    }

    @Override
    public Usuario guardar(Usuario u) {
        if (u.getId() == null) {
            Number id = insertar.executeAndReturnKey(Map.of(
                    "username", u.getUsername(),
                    "password", u.getPassword(),
                    "nombre", u.getNombre(),
                    "rol", u.getRol().name(),
                    "activo", u.getActivo()));
            u.setId(id.longValue());
        } else {
            jdbc.update("UPDATE usuarios SET password = ?, nombre = ?, rol = ?, activo = ? WHERE id = ?",
                    u.getPassword(), u.getNombre(), u.getRol().name(), u.getActivo(), u.getId());
        }
        return u;
    }
}
