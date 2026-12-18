package com.upeu.bomstart.seguridad;

import com.upeu.bomstart.dao.UsuarioDao;
import com.upeu.bomstart.models.Usuario;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * S13: el puente entre Spring Security y NUESTRA tabla de usuarios.
 * Al iniciar sesión, Spring llama a loadUserByUsername, recibe el hash guardado
 * y lo compara con la contraseña escrita usando el PasswordEncoder (BCrypt).
 * Usa el DAO: funciona igual con bomstart.persistencia=jdbc o jpa.
 */
@Service
public class UsuarioDetailsServiceImpl implements UserDetailsService {

    private final UsuarioDao usuarioDao;

    public UsuarioDetailsServiceImpl(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario u = usuarioDao.buscarPorUsername(username == null ? "" : username.trim().toLowerCase())
                // El mensaje no se muestra al usuario: la pantalla dice "usuario o contraseña incorrectos"
                .orElseThrow(() -> new UsernameNotFoundException("No existe el usuario " + username));
        return User.withUsername(u.getUsername())
                .password(u.getPassword())          // hash BCrypt
                .roles(u.getRol().name())           // ADMIN → ROLE_ADMIN
                .disabled(!Boolean.TRUE.equals(u.getActivo()))
                .build();
    }
}
