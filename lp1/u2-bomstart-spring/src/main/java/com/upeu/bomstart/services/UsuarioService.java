package com.upeu.bomstart.services;

import com.upeu.bomstart.models.Usuario;

import java.util.List;

/** S13: administración de usuarios (solo ADMIN). */
public interface UsuarioService {

    List<Usuario> listar();

    /** Registra un usuario nuevo. passwordPlano se convierte en hash BCrypt antes de guardar. */
    Usuario registrar(Usuario usuario, String passwordPlano);

    /** Activa o desactiva. Un usuario no puede desactivarse a sí mismo. */
    Usuario cambiarEstado(Long id, String usernameActual);
}
