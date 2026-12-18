package com.upeu.bomstart.dao;

import com.upeu.bomstart.models.Usuario;

import java.util.List;
import java.util.Optional;

/** S13: contrato de acceso a datos de Usuario, con implementación JDBC y JPA como los demás DAO. */
public interface UsuarioDao {

    List<Usuario> listar();

    Optional<Usuario> buscarPorId(Long id);

    /** Lo usa Spring Security al iniciar sesión. */
    Optional<Usuario> buscarPorUsername(String username);

    boolean existeUsername(String username);

    Usuario guardar(Usuario usuario);
}
