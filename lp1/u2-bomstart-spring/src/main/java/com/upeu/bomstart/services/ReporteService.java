package com.upeu.bomstart.services;

import com.upeu.bomstart.dto.ResumenVentas;
import com.upeu.bomstart.dto.VentaPorDia;
import com.upeu.bomstart.dto.VentaPorProducto;

import java.time.LocalDate;
import java.util.List;

/** S10: reportes sobre las ventas registradas. */
public interface ReporteService {

    ResumenVentas resumen(LocalDate desde, LocalDate hasta);

    List<VentaPorDia> ventasPorDia(LocalDate desde, LocalDate hasta);

    List<VentaPorProducto> productosMasVendidos(LocalDate desde, LocalDate hasta, int limite);
}
