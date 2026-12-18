package com.upeu.bomstart.dao;

import com.upeu.bomstart.models.Usuario;
import com.upeu.bomstart.repository.UsuarioRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** S13: DAO de usuarios con ORM (Spring Data JPA). */
@Repository
@ConditionalOnProperty(name = "bomstart.persistencia", havingValue = "jpa", matchIfMissing = true)
public class UsuarioDaoJpa implements UsuarioDao {

    private final UsuarioRepository repositorio;

    public UsuarioDaoJpa(UsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public List<Usuario> listar() {
        return repositorio.findAll(Sort.by("username"));
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    @Override
    public Optional<Usuario> buscarPorUsername(String username) {
        return repositorio.findByUsername(username);
    }

    @Override
    public boolean existeUsername(String username) {
        return repositorio.existsByUsername(username);
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        return repositorio.save(usuario);
    }
}
