package com.upeu.bomstart.controller;

import com.upeu.bomstart.services.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** Landing page y ruta de verificación de la conexión a la base de datos. */
@Controller
public class HomeController {

    private final ProductoService servicio;

    public HomeController(ProductoService servicio) {
        this.servicio = servicio;
    }

    /** GET / → templates/index.html (landing con Bootstrap e indicadores reales) */
    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("totalProductos", servicio.contar());
        model.addAttribute("activos", servicio.contarActivos());
        model.addAttribute("stockBajo", servicio.contarStockBajo());
        return "index";
    }

    /**
     * GET /estado → texto plano. Sirve para verificar, antes de hacer vistas,
     * que la aplicación arrancó y llega a la base de datos.
     */
    @GetMapping("/estado")
    @ResponseBody
    public String estado() {
        return "OK: BomStart conectado a la base de datos. Productos registrados: " + servicio.contar();
    }
}
