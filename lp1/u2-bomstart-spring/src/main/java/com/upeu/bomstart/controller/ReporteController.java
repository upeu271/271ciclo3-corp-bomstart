package com.upeu.bomstart.controller;

import com.upeu.bomstart.services.ReporteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/** S10: reporte de ventas con filtro de fechas. Es un GET: el filtro queda en la URL y se puede compartir. */
@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reportes;

    public ReporteController(ReporteService reportes) {
        this.reportes = reportes;
    }

    @GetMapping("/ventas")
    public String ventas(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                         @RequestParam(defaultValue = "5") int top,
                         Model model) {
        LocalDate hoy = LocalDate.now();
        desde = desde != null ? desde : hoy.withDayOfYear(1);
        hasta = hasta != null ? hasta : hoy;
        top = Math.max(1, Math.min(top, 20));
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("top", top);
        model.addAttribute("resumen", reportes.resumen(desde, hasta));
        model.addAttribute("porDia", reportes.ventasPorDia(desde, hasta));
        model.addAttribute("masVendidos", reportes.productosMasVendidos(desde, hasta, top));
        return "reportes/ventas";
    }
}
