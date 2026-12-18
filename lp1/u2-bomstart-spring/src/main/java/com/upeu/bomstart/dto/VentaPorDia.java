package com.upeu.bomstart.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** S10: una fila del reporte "ventas por día". */
public record VentaPorDia(LocalDate dia, long ventas, BigDecimal total) {
}
