package com.upeu.bomstart.controller;

import com.upeu.bomstart.models.Rol;
import com.upeu.bomstart.models.Usuario;
import com.upeu.bomstart.services.ReglaNegocioException;
import com.upeu.bomstart.services.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/** S13: administración de usuarios. SeguridadConfig exige ROLE_ADMIN para /usuarios/**. */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    /**
     * Asignación masiva: nadie puede mandar id, password (hash) ni activo desde el formulario.
     * La contraseña llega en el parámetro "clave" y el servicio la convierte en hash.
     */
    @InitBinder("usuario")
    void campos(WebDataBinder binder) {
        binder.setDisallowedFields("id", "password", "activo");
    }

    @ModelAttribute("roles")
    public Rol[] roles() {
        return Rol.values();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", servicio.listar());
        return "usuarios/listar";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Usuario u = new Usuario();
        u.setRol(Rol.VENDEDOR);
        model.addAttribute("usuario", u);
        return "usuarios/formulario";
    }

    @PostMapping("/registrar")
    public String registrar(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult resultado,
                            @RequestParam(defaultValue = "") String clave, RedirectAttributes flash) {
        if (!resultado.hasErrors()) {
            try {
                Usuario u = servicio.registrar(usuario, clave);
                flash.addFlashAttribute("exito", "Usuario " + u.getUsername() + " registrado como " + u.getRol() + ".");
                return "redirect:/usuarios";
            } catch (ReglaNegocioException e) {
                if ("password".equals(e.getCampo())) {
                    resultado.reject("clave", e.getMessage());
                } else {
                    resultado.rejectValue(e.getCampo(), "regla", e.getMessage());
                }
            }
        }
        return "usuarios/formulario";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        try {
            Usuario u = servicio.cambiarEstado(id, principal.getName());
            flash.addFlashAttribute("exito", "Usuario " + u.getUsername() + (u.getActivo() ? " activado." : " desactivado."));
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}
