package com.upeu.bomstart.seguridad;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * S13: agrega a TODAS las vistas quién inició sesión y si es ADMIN,
 * para mostrar u ocultar menús y botones según el rol (navegación según permisos).
 * Ocultar un botón NO es seguridad: la regla real está en SeguridadConfig.
 */
@ControllerAdvice
public class UsuarioActualAdvice {

    @ModelAttribute("usuarioActual")
    public String usuarioActual(Authentication auth) {
        return auth == null ? null : auth.getName();
    }

    @ModelAttribute("esAdmin")
    public boolean esAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
