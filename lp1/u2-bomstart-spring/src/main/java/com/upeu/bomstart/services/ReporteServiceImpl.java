package com.upeu.bomstart.services;

import com.upeu.bomstart.dao.VentaDao;
import com.upeu.bomstart.dto.ResumenVentas;
import com.upeu.bomstart.dto.VentaPorDia;
import com.upeu.bomstart.dto.VentaPorProducto;
import com.upeu.bomstart.models.Venta;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * S10: reportes. Las agregaciones pesadas (unidades, ranking de productos) las hace la base de
 * datos con SUM y GROUP BY; el agrupado por día se hace aquí con Java sobre las cabeceras,
 * para comparar las dos formas.
 */
@Service
@Transactional(readOnly = true)
public class ReporteServiceImpl implements ReporteService {

    private final VentaDao ventaDao;

    public ReporteServiceImpl(VentaDao ventaDao) {
        this.ventaDao = ventaDao;
    }

    @Override
    public ResumenVentas resumen(LocalDate desde, LocalDate hasta) {
        VentaServiceImpl.validarRango(desde, hasta);
        List<Venta> ventas = ventaDao.listar(inicio(desde), fin(hasta));
        BigDecimal total = ventas.stream().map(Venta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ResumenVentas(ventas.size(), ventaDao.sumarUnidades(inicio(desde), fin(hasta)), total);
    }

    @Override
    public List<VentaPorDia> ventasPorDia(LocalDate desde, LocalDate hasta) {
        VentaServiceImpl.validarRango(desde, hasta);
        Map<LocalDate, BigDecimal> totales = new TreeMap<>();
        Map<LocalDate, Long> conteo = new TreeMap<>();
        for (Venta v : ventaDao.listar(inicio(desde), fin(hasta))) {
            LocalDate dia = v.getFecha().toLocalDate();
            totales.merge(dia, v.getTotal(), BigDecimal::add);
            conteo.merge(dia, 1L, Long::sum);
        }
        return totales.entrySet().stream()
                .map(e -> new VentaPorDia(e.getKey(), conteo.get(e.getKey()), e.getValue()))
                .toList();
    }

    @Override
    public List<VentaPorProducto> productosMasVendidos(LocalDate desde, LocalDate hasta, int limite) {
        VentaServiceImpl.validarRango(desde, hasta);
        return ventaDao.productosMasVendidos(inicio(desde), fin(hasta), limite);
    }

    private static LocalDateTime inicio(LocalDate desde) {
        return desde.atStartOfDay();
    }

    private static LocalDateTime fin(LocalDate hasta) {
        return hasta.plusDays(1).atStartOfDay();
    }
}
