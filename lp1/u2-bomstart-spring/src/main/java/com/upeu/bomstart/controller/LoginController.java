package com.upeu.bomstart.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * S13: solo MUESTRA las vistas. El POST /login y el POST /logout los procesa
 * Spring Security (sus filtros), no un controlador nuestro.
 */
@Controller
public class LoginController {

    /** GET /login → formulario. Si ya inició sesión, lo lleva al inicio. */
    @GetMapping("/login")
    public String login(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        return "login";
    }

    /** GET /acceso-denegado → 403: inició sesión, pero su rol no le permite esa ruta. */
    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "error/403";
    }
}
