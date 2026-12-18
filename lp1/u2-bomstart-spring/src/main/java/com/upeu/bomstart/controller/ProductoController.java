package com.upeu.bomstart.controller;

import com.upeu.bomstart.models.Categoria;
import com.upeu.bomstart.models.Producto;
import com.upeu.bomstart.services.CategoriaService;
import com.upeu.bomstart.services.ProductoService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador (la C de MVC): recibe la petición, pide los datos al servicio,
 * los pone en el Model y elige la vista. No sabe nada de SQL.
 *
 * Rutas del CRUD:
 *   GET  /productos               listar
 *   GET  /productos/nuevo         formulario vacío
 *   GET  /productos/{id}/editar   formulario con los datos
 *   POST /productos/guardar       registra o actualiza  → redirige al listado
 *   POST /productos/{id}/eliminar elimina               → redirige al listado
 *
 * S8: @Valid + BindingResult validan en el servidor; los errores vuelven al formulario
 * campo por campo. RecursoNoEncontradoException ya no se captura aquí: la atiende
 * ManejadorGlobalErrores y muestra la página 404 propia.
 */
@Controller
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService servicio;
    private final CategoriaService categoriaService;

    public ProductoController(ProductoService servicio, CategoriaService categoriaService) {
        this.servicio = servicio;
        this.categoriaService = categoriaService;
    }

    /**
     * S9: un método con @ModelAttribute se ejecuta antes de CADA método de este controlador
     * y pone las categorías en el Model: el formulario las necesita para el select
     * y el listado para el filtro.
     */
    @ModelAttribute("categorias")
    public List<Categoria> categorias() {
        return categoriaService.listar();
    }

    /**
     * GET /productos              → todos
     * GET /productos?categoria=2  → solo los de la categoría 2 (S9: navegación entre objetos)
     */
    @GetMapping
    public String listar(@RequestParam(required = false) Long categoria, Model model) {
        if (categoria != null) {
            model.addAttribute("productos", servicio.listarPorCategoria(categoria));
            model.addAttribute("categoriaActual", categoriaService.buscar(categoria));
        } else {
            model.addAttribute("productos", servicio.listar());
        }
        model.addAttribute("stockBajo", servicio.contarStockBajo());
        return "productos/listar";
    }

    /** GET /productos/nuevo → formulario con un Producto vacío */
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Producto producto = new Producto();
        producto.setCategoria(new Categoria()); // el select usa categoria.id
        model.addAttribute("producto", producto);
        return "productos/formulario";
    }

    /** GET /productos/{id}/editar → el mismo formulario, con los datos del producto */
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("producto", servicio.buscar(id)); // si no existe → página 404
        return "productos/formulario";
    }

    /**
     * POST /productos/guardar.
     * 1. Spring llena el Producto con los campos del formulario (data binding).
     * 2. @Valid revisa las anotaciones de Producto; los errores quedan en BindingResult.
     *    BindingResult debe ir JUSTO después del objeto validado.
     * 3. Si hay errores, se vuelve al formulario (sin redirigir) para mostrarlos.
     */
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("producto") Producto producto, BindingResult resultado,
                          Model model, RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            return "productos/formulario";
        }
        boolean esNuevo = producto.getId() == null;
        try {
            Producto guardado = servicio.guardar(producto);
            flash.addFlashAttribute("exito", (esNuevo ? "Producto registrado: " : "Producto actualizado: ") + guardado.getNombre());
            return "redirect:/productos";
        } catch (ReglaNegocioException e) {
            if (e.getCampo() != null) {
                resultado.rejectValue(e.getCampo(), "regla", e.getMessage()); // junto al campo
            } else {
                model.addAttribute("error", e.getMessage());                 // arriba del formulario
            }
            return "productos/formulario";
        }
    }

    /** POST /productos/{id}/eliminar. Nunca se elimina con GET: un enlace o un buscador podría dispararlo. */
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        String nombre = servicio.buscar(id).getNombre(); // si no existe → página 404
        servicio.eliminar(id);
        flash.addFlashAttribute("exito", "Producto eliminado: " + nombre);
        return "redirect:/productos";
    }
}
