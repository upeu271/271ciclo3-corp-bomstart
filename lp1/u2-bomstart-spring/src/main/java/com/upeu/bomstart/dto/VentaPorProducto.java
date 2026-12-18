package com.upeu.bomstart.dto;

import java.math.BigDecimal;

/** S10: una fila del reporte "productos más vendidos". */
public record VentaPorProducto(String codigo, String nombre, Long unidades, BigDecimal importe) {
}
