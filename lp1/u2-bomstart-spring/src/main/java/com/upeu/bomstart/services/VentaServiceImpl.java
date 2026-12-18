package com.upeu.bomstart.services;

import com.upeu.bomstart.dao.ProductoDao;
import com.upeu.bomstart.dao.VentaDao;
import com.upeu.bomstart.models.DetalleVenta;
import com.upeu.bomstart.models.Producto;
import com.upeu.bomstart.models.Venta;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * S10: registro atómico de una venta (cabecera–detalle).
 *
 * @Transactional en registrar: si CUALQUIER paso falla (un producto sin stock en la
 * tercera línea, un error de la base de datos al guardar), se deshace TODO: no queda una
 * venta a medias ni stock descontado. Es la "A" de ACID (atomicidad).
 */
@Service
@Transactional(readOnly = true)
public class VentaServiceImpl implements VentaService {

    private static final int MAX_LINEAS = 30;

    private final VentaDao ventaDao;
    private final ProductoDao productoDao;

    public VentaServiceImpl(VentaDao ventaDao, ProductoDao productoDao) {
        this.ventaDao = ventaDao;
        this.productoDao = productoDao;
    }

    @Override
    @Transactional
    public Venta registrar(Venta formulario) {
        // 1. Juntar las líneas del formulario: se ignoran las vacías y se suman las de un mismo producto
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (DetalleVenta d : formulario.getDetalles()) {
            if (d == null || d.getProducto() == null || d.getProducto().getId() == null) {
                continue; // fila vacía
            }
            if (d.getCantidad() == null || d.getCantidad() <= 0) {
                throw new ReglaNegocioException("detalles", "Cada línea debe tener una cantidad mayor que cero.");
            }
            cantidades.merge(d.getProducto().getId(), d.getCantidad(), Integer::sum);
        }
        if (cantidades.isEmpty()) {
            throw new ReglaNegocioException("detalles", "Agrega al menos un producto a la venta.");
        }
        if (cantidades.size() > MAX_LINEAS) {
            throw new ReglaNegocioException("detalles", "Una venta admite hasta " + MAX_LINEAS + " productos distintos.");
        }

        // 2. Armar la venta con datos de la BASE DE DATOS (nunca se confía en el precio que manda el navegador)
        Venta venta = new Venta();
        venta.setCliente(formulario.getCliente() == null ? null : formulario.getCliente().trim());
        venta.setVendedor(formulario.getVendedor());
        venta.setFecha(LocalDateTime.now());
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> linea : cantidades.entrySet()) {
            Producto p = productoDao.buscarPorId(linea.getKey())
                    .orElseThrow(() -> new ReglaNegocioException("detalles", "Uno de los productos ya no existe."));
            int cantidad = linea.getValue();
            if (!Boolean.TRUE.equals(p.getActivo())) {
                throw new ReglaNegocioException("detalles", p.getNombre() + " está inactivo y no se puede vender.");
            }
            // 3. Descontar stock en la base de datos SOLO si alcanza (UPDATE ... WHERE stock >= ?)
            if (!productoDao.descontarStock(p.getId(), cantidad)) {
                throw new ReglaNegocioException("detalles", "Stock insuficiente para " + p.getNombre()
                        + ": hay " + p.getStock() + " y pediste " + cantidad + ".");
            }
            DetalleVenta d = new DetalleVenta();
            d.setProducto(p);
            d.setCantidad(cantidad);
            d.setPrecioUnitario(p.getPrecio());
            d.setSubtotal(p.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
            venta.agregar(d);
            total = total.add(d.getSubtotal());
        }
        venta.setTotal(total);

        // 4. Guardar cabecera y detalles
        return ventaDao.guardar(venta);
    }

    @Override
    public Venta buscar(Long id) {
        return ventaDao.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la venta N.° " + id + "."));
    }

    @Override
    public List<Venta> listar(LocalDate desde, LocalDate hasta, String vendedor) {
        validarRango(desde, hasta);
        LocalDateTime inicio = desde.atStartOfDay();
        LocalDateTime fin = hasta.plusDays(1).atStartOfDay(); // hasta incluido
        return (vendedor == null)
                ? ventaDao.listar(inicio, fin)
                : ventaDao.listarPorVendedor(inicio, fin, vendedor);
    }

    static void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new ReglaNegocioException("Indica la fecha inicial y la final.");
        }
        if (desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha inicial no puede ser posterior a la final.");
        }
    }
}
