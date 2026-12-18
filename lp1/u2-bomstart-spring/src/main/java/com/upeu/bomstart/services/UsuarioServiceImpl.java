package com.upeu.bomstart.services;

import com.upeu.bomstart.dao.UsuarioDao;
import com.upeu.bomstart.models.Usuario;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioDao usuarioDao;
    private final PasswordEncoder encoder;

    public UsuarioServiceImpl(UsuarioDao usuarioDao, PasswordEncoder encoder) {
        this.usuarioDao = usuarioDao;
        this.encoder = encoder;
    }

    @Override
    public List<Usuario> listar() {
        return usuarioDao.listar();
    }

    @Override
    public Usuario registrar(Usuario usuario, String passwordPlano) {
        String username = usuario.getUsername() == null ? "" : usuario.getUsername().trim().toLowerCase();
        if (usuarioDao.existeUsername(username)) {
            throw new ReglaNegocioException("username", "El usuario " + username + " ya existe.");
        }
        if (passwordPlano == null || passwordPlano.length() < 8) {
            throw new ReglaNegocioException("password", "La contraseña debe tener al menos 8 caracteres.");
        }
        usuario.setUsername(username);
        usuario.setNombre(usuario.getNombre().trim());
        usuario.setPassword(encoder.encode(passwordPlano)); // BCrypt: el texto plano no se guarda nunca
        usuario.setActivo(true);
        return usuarioDao.guardar(usuario);
    }

    @Override
    public Usuario cambiarEstado(Long id, String usernameActual) {
        Usuario u = usuarioDao.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id + "."));
        if (u.getUsername().equals(usernameActual)) {
            throw new ReglaNegocioException("No puedes desactivar tu propio usuario.");
        }
        u.setActivo(!Boolean.TRUE.equals(u.getActivo()));
        return usuarioDao.guardar(u);
    }
}
