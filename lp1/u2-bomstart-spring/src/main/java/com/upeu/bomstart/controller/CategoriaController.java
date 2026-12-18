package com.upeu.bomstart.controller;

import com.upeu.bomstart.models.Categoria;
import com.upeu.bomstart.services.CategoriaService;
import com.upeu.bomstart.services.ReglaNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

/** S9: CRUD de categorías, con el mismo patrón que ProductoController. */
@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService servicio;

    public CategoriaController(CategoriaService servicio) {
        this.servicio = servicio;
    }

    /** GET /categorias → listado con cuántos productos tiene cada una */
    @GetMapping
    public String listar(Model model) {
        Map<Long, Long> conteo = new LinkedHashMap<>();
        servicio.listar().forEach(c -> conteo.put(c.getId(), servicio.contarProductos(c.getId())));
        model.addAttribute("categorias", servicio.listar());
        model.addAttribute("conteo", conteo);
        return "categorias/listar";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("categoria", new Categoria());
        return "categorias/formulario";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("categoria", servicio.buscar(id));
        return "categorias/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("categoria") Categoria categoria, BindingResult resultado,
                          RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            return "categorias/formulario";
        }
        boolean esNueva = categoria.getId() == null;
        try {
            Categoria guardada = servicio.guardar(categoria);
            flash.addFlashAttribute("exito", (esNueva ? "Categoría registrada: " : "Categoría actualizada: ") + guardada.getNombre());
            return "redirect:/categorias";
        } catch (ReglaNegocioException e) {
            resultado.rejectValue(e.getCampo() != null ? e.getCampo() : "nombre", "regla", e.getMessage());
            return "categorias/formulario";
        }
    }

    /** La regla "no eliminar si tiene productos" vuelve al listado con el mensaje, no a una página de error. */
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            String nombre = servicio.buscar(id).getNombre();
            servicio.eliminar(id);
            flash.addFlashAttribute("exito", "Categoría eliminada: " + nombre);
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categorias";
    }
}
