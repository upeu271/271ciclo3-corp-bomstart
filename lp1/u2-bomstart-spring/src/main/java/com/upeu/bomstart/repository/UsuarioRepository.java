package com.upeu.bomstart.repository;

import com.upeu.bomstart.models.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** S13: repositorio de Spring Data para la implementación JPA del DAO de usuarios. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);
}
