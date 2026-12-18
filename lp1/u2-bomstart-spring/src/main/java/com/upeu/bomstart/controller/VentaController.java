package com.upeu.bomstart.controller;

import com.upeu.bomstart.models.DetalleVenta;
import com.upeu.bomstart.models.Producto;
import com.upeu.bomstart.models.Venta;
import com.upeu.bomstart.services.ProductoService;
import com.upeu.bomstart.services.ReglaNegocioException;
import com.upeu.bomstart.services.VentaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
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

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

/**
 * S10: la operación del dominio. Un formulario compuesto (cabecera + filas de detalle)
 * se envía una sola vez; Spring llena venta.detalles[0], venta.detalles[1]... a partir de
 * los nombres de los campos: name="detalles[0].producto.id", name="detalles[0].cantidad".
 */
@Controller
@RequestMapping("/ventas")
public class VentaController {

    private final VentaService ventas;
    private final ProductoService productos;

    public VentaController(VentaService ventas, ProductoService productos) {
        this.ventas = ventas;
        this.productos = productos;
    }

    /** Solo los productos activos se pueden vender. */
    @ModelAttribute("productosVenta")
    public List<Producto> productosVenta() {
        return productos.listar().stream().filter(p -> Boolean.TRUE.equals(p.getActivo())).toList();
    }

    /** GET /ventas?desde=2027-03-01&hasta=2027-03-31 → listado de cabeceras con su total */
    @GetMapping
    public String listar(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                         Authentication auth, Model model) {
        LocalDate hoy = LocalDate.now();
        desde = desde != null ? desde : hoy.withDayOfYear(1); // por defecto: desde el 1 de enero
        hasta = hasta != null ? hasta : hoy;
        // S14: la consulta depende del usuario activo. ADMIN ve todas; VENDEDOR, solo las suyas.
        String vendedor = esAdmin(auth) ? null : auth.getName();
        List<Venta> lista = ventas.listar(desde, hasta, vendedor);
        model.addAttribute("soloMias", vendedor != null);
        model.addAttribute("ventas", lista);
        model.addAttribute("totalPeriodo", lista.stream().map(Venta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        return "ventas/listar";
    }

    /** GET /ventas/nueva → formulario con una fila de detalle vacía */
    @GetMapping("/nueva")
    public String nueva(Model model) {
        Venta venta = new Venta();
        venta.setCliente("Cliente varios");
        venta.getDetalles().add(filaVacia());
        model.addAttribute("venta", venta);
        return "ventas/formulario";
    }

    /** POST /ventas/registrar → registra y muestra el comprobante (PRG) */
    @PostMapping("/registrar")
    public String registrar(@Valid @ModelAttribute("venta") Venta venta, BindingResult resultado,
                            Principal principal, RedirectAttributes flash) {
        // S13: el vendedor es quien inició sesión, nunca un dato que venga del formulario
        venta.setVendedor(principal.getName());
        if (!resultado.hasErrors()) {
            try {
                Venta registrada = ventas.registrar(venta);
                flash.addFlashAttribute("exito", "Venta N.° " + registrada.getId() + " registrada por S/ " + registrada.getTotal() + ".");
                return "redirect:/ventas/" + registrada.getId();
            } catch (ReglaNegocioException e) {
                resultado.reject("regla", e.getMessage()); // error general del formulario
            }
        }
        if (venta.getDetalles().isEmpty()) {
            venta.getDetalles().add(filaVacia());
        }
        return "ventas/formulario";
    }

    /** GET /ventas/{id} → comprobante con cabecera y detalles */
    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Authentication auth, Model model) {
        Venta venta = ventas.buscar(id);
        // S14: sin esta verificación, un vendedor podía ver la venta de otro cambiando el número en la URL
        // (incidencia INC-02). AccessDeniedException la atiende Spring Security: página 403.
        if (!esAdmin(auth) && !auth.getName().equals(venta.getVendedor())) {
            throw new AccessDeniedException("La venta N.° " + id + " es de otro vendedor.");
        }
        model.addAttribute("venta", venta);
        return "ventas/detalle";
    }

    private static boolean esAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private static DetalleVenta filaVacia() {
        DetalleVenta d = new DetalleVenta();
        d.setProducto(new Producto());
        d.setCantidad(1);
        return d;
    }
}
