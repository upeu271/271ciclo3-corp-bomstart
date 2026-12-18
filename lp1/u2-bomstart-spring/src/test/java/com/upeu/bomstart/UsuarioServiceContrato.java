package com.upeu.bomstart;

import com.upeu.bomstart.models.Rol;
import com.upeu.bomstart.models.Usuario;
import com.upeu.bomstart.services.ReglaNegocioException;
import com.upeu.bomstart.services.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * S14: contrato de las reglas de usuarios. Igual que ProductoServiceContrato,
 * lo ejecutan UsuarioServiceJdbcTests y UsuarioServiceJpaTests con cada implementación del DAO.
 * @Transactional: lo que registra cada prueba se deshace al terminar.
 */
@Transactional
abstract class UsuarioServiceContrato {

    @Autowired
    UsuarioService servicio;

    @Autowired
    PasswordEncoder encoder;

    static Usuario nuevo(String username) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setNombre("Usuario de prueba");
        u.setRol(Rol.VENDEDOR);
        return u;
    }

    @Test
    void registrarGuardaElHashYNoLaContrasena() {
        Usuario u = servicio.registrar(nuevo("Pedro.Q"), "clave-segura-1");
        assertThat(u.getId()).isNotNull();
        assertThat(u.getUsername()).isEqualTo("pedro.q");                 // normalizado
        assertThat(u.getPassword()).startsWith("$2a$").hasSize(60);       // BCrypt
        assertThat(u.getPassword()).doesNotContain("clave-segura-1");
        assertThat(encoder.matches("clave-segura-1", u.getPassword())).isTrue();
    }

    @Test
    void noSeRepiteElUsuario() {
        assertThatThrownBy(() -> servicio.registrar(nuevo("vendedor"), "otra-clave-123"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ya existe");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1234567"})
    void contrasenaCortaSeRechaza(String clave) {
        assertThatThrownBy(() -> servicio.registrar(nuevo("nuevo.usuario"), clave))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("8 caracteres");
    }

    @Test
    void nadiePuedeDesactivarseASiMismo() {
        Usuario admin = servicio.listar().stream().filter(u -> u.getUsername().equals("admin")).findFirst().orElseThrow();
        assertThatThrownBy(() -> servicio.cambiarEstado(admin.getId(), "admin"))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void elAdminActivaYDesactivaAOtro() {
        Usuario lucia = servicio.listar().stream().filter(u -> u.getUsername().equals("lucia")).findFirst().orElseThrow();
        assertThat(lucia.getActivo()).isFalse();
        assertThat(servicio.cambiarEstado(lucia.getId(), "admin").getActivo()).isTrue();
    }
}
